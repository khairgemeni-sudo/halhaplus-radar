package com.halhaplus.radar.engine

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.preferences.FloatingSide
import com.halhaplus.radar.data.repository.RadarRepository
import com.halhaplus.radar.ui.theme.AppThemeStyle
import com.halhaplus.radar.ui.theme.RadarThemePalette
import com.halhaplus.radar.ui.theme.paletteFor
import com.halhaplus.radar.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HuntOverlayManager(
    private val context: Context,
    private val actionExecutor: HuntActionExecutor,
    private val repository: RadarRepository
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var currentOverlayView: View? = null
    private var dismissRunnable: Runnable? = null

    fun showOverlay(
        payload: HuntAlertPayload,
        mode: AlertDisplayMode,
        floatingSide: FloatingSide,
        autoDismissSec: Int,
        themeStyle: AppThemeStyle = AppThemeStyle.GOLD_NEON
    ): Boolean {
        if (!PermissionUtils.canDrawOverlays(context)) {
            return false
        }

        val palette = paletteFor(themeStyle)

        mainHandler.post {
            dismissCurrentOverlayInternal()
            val view = when (mode) {
                AlertDisplayMode.CENTER_POPUP -> buildCenterPopupView(payload, palette)
                else -> buildSideFloatingView(payload, floatingSide, palette)
            }
            val layoutParams = when (mode) {
                AlertDisplayMode.CENTER_POPUP -> createCenterLayoutParams()
                else -> createSideLayoutParams(floatingSide, focusable = false)
            }

            try {
                windowManager.addView(view, layoutParams)
                currentOverlayView = view
                if (autoDismissSec > 0 && mode != AlertDisplayMode.CENTER_POPUP) {
                    scheduleAutoDismiss(autoDismissSec)
                }
            } catch (_: Exception) {
                currentOverlayView = null
            }
        }
        return true
    }

    fun dismiss() {
        mainHandler.post {
            dismissCurrentOverlayInternal()
        }
    }

    private fun scheduleAutoDismiss(seconds: Int) {
        cancelAutoDismiss()
        val runnable = Runnable { dismissCurrentOverlayInternal() }
        dismissRunnable = runnable
        mainHandler.postDelayed(runnable, seconds * 1000L)
    }

    private fun cancelAutoDismiss() {
        dismissRunnable?.let { mainHandler.removeCallbacks(it) }
        dismissRunnable = null
    }

    private fun dismissCurrentOverlayInternal() {
        cancelAutoDismiss()
        val view = currentOverlayView ?: return
        currentOverlayView = null
        try {
            windowManager.removeView(view)
        } catch (_: Exception) {
            // Already removed
        }
    }

    private fun createSideLayoutParams(
        side: FloatingSide,
        focusable: Boolean
    ): WindowManager.LayoutParams {
        val screenWidth = context.resources.displayMetrics.widthPixels
        val cardWidth = (screenWidth * 0.86f).toInt()
        val flags = if (focusable) {
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }

        val horizontalGravity = if (side == FloatingSide.RIGHT) Gravity.END else Gravity.START
        return WindowManager.LayoutParams(
            cardWidth,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or horizontalGravity
            y = dp(92)
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
    }

    private fun createCenterLayoutParams(): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_DIM_BEHIND,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            dimAmount = 0.55f
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }
    }

    private fun buildSideFloatingView(
        payload: HuntAlertPayload,
        side: FloatingSide,
        palette: RadarThemePalette
    ): View {
        val isWhatsApp = TargetPackages.isWhatsApp(payload.appPackage)
        val appAccent = if (isWhatsApp) Color.parseColor("#25D366") else Color.parseColor("#229ED9")
        val cardBg = palette.surfaceSolid.toArgb()
        val accent = palette.accent.toArgb()
        val accentContrast = palette.accentContrast.toArgb()
        val accentSoft = palette.accentSoft.toArgb()
        val textPrimary = palette.textPrimary.toArgb()
        val textSecondary = palette.textSecondary.toArgb()
        val inputBg = palette.inputBg.toArgb()
        val borderColor = palette.surfaceBorder.toArgb()
        val elevated = palette.surfaceElevated.toArgb()

        val root = FrameLayout(context).apply {
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            elevation = dp(12).toFloat()

            val radii = if (side == FloatingSide.RIGHT) {
                floatArrayOf(
                    dp(22).toFloat(), dp(22).toFloat(),
                    0f, 0f,
                    0f, 0f,
                    dp(22).toFloat(), dp(22).toFloat()
                )
            } else {
                floatArrayOf(
                    0f, 0f,
                    dp(22).toFloat(), dp(22).toFloat(),
                    dp(22).toFloat(), dp(22).toFloat(),
                    0f, 0f
                )
            }

            background = GradientDrawable().apply {
                setColor(cardBg)
                cornerRadii = radii
                setStroke(dp(2), accent)
            }
        }

        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        headerRow.addView(createBadge(TargetPackages.displayName(payload.appPackage), appAccent, Color.WHITE))
        headerRow.addView(spacerHorizontal(6))
        headerRow.addView(createBadge("# ${payload.matchedKeyword}", accentSoft, accent))
        headerRow.addView(View(context).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
        headerRow.addView(createCloseButton(elevated, textSecondary) { dismissCurrentOverlayInternal() })
        card.addView(headerRow)
        card.addView(spacerVertical(8))

        card.addView(
            TextView(context).apply {
                text = payload.senderName.ifBlank { payload.groupName.ifBlank { "مرسل غير معروف" } }
                setTextColor(textPrimary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
        )

        if (payload.isGroupChat) {
            card.addView(
                TextView(context).apply {
                    text = "في مجموعة: ${payload.groupName}"
                    setTextColor(textSecondary)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
            )
        }

        card.addView(spacerVertical(6))

        card.addView(
            TextView(context).apply {
                text = payload.messageText
                setTextColor(textPrimary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                maxLines = 4
                ellipsize = TextUtils.TruncateAt.END
                setPadding(dp(10), dp(8), dp(10), dp(8))
                background = roundedDrawable(inputBg, dp(12), borderColor)
            }
        )

        val replyContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val replyInput = createReplyEditText(payload.suggestedReply, inputBg, borderColor, textPrimary, textSecondary)
        replyContainer.addView(spacerVertical(8))
        replyContainer.addView(replyInput)
        replyContainer.addView(spacerVertical(6))
        replyContainer.addView(
            createActionButton(
                label = "إرسال الرد الآن",
                bgColor = accent,
                textColor = accentContrast,
                fullWidth = true
            ) {
                val text = replyInput.text?.toString()?.trim().orEmpty()
                handleSendQuickReply(payload, text)
            }
        )
        card.addView(replyContainer)
        card.addView(spacerVertical(10))

        val actionsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        actionsRow.addView(
            createActionButton(
                label = "فتح الرسالة",
                bgColor = palette.accent2.toArgb(),
                textColor = Color.WHITE,
                weight = 1f
            ) {
                dismissCurrentOverlayInternal()
                if (payload.isPreview) {
                    actionExecutor.showToast("معاينة: سيتم فتح الرسالة مباشرة في ${TargetPackages.displayName(payload.appPackage)}")
                } else {
                    actionExecutor.openMessageDirectly(payload.huntId, payload.appPackage)
                }
            }
        )
        actionsRow.addView(spacerHorizontal(6))
        actionsRow.addView(
            createActionButton(
                label = "رد سريع",
                bgColor = accent,
                textColor = accentContrast,
                weight = 1f
            ) {
                cancelAutoDismiss()
                if (replyContainer.visibility == View.GONE) {
                    replyContainer.visibility = View.VISIBLE
                    try {
                        val focusableParams = createSideLayoutParams(side, focusable = true)
                        windowManager.updateViewLayout(root, focusableParams)
                        replyInput.requestFocus()
                    } catch (_: Exception) {
                        // Ignore layout update race
                    }
                } else {
                    val text = replyInput.text?.toString()?.trim().orEmpty()
                    handleSendQuickReply(payload, text)
                }
            }
        )
        actionsRow.addView(spacerHorizontal(6))
        actionsRow.addView(
            createActionButton(
                label = "خاص",
                bgColor = elevated,
                textColor = textPrimary,
                borderColor = borderColor,
                weight = 0.8f
            ) {
                dismissCurrentOverlayInternal()
                if (payload.isPreview) {
                    actionExecutor.showToast("معاينة: سيتم فتح مراسلة خاص مع ${payload.senderName}")
                } else {
                    actionExecutor.openPrivateChat(payload.appPackage, payload.senderName)
                }
            }
        )

        card.addView(actionsRow)
        root.addView(card)
        return root
    }

    private fun buildCenterPopupView(
        payload: HuntAlertPayload,
        palette: RadarThemePalette
    ): View {
        val isWhatsApp = TargetPackages.isWhatsApp(payload.appPackage)
        val appAccent = if (isWhatsApp) Color.parseColor("#25D366") else Color.parseColor("#229ED9")
        val cardBg = palette.surfaceSolid.toArgb()
        val accent = palette.accent.toArgb()
        val accent2 = palette.accent2.toArgb()
        val accentContrast = palette.accentContrast.toArgb()
        val accentSoft = palette.accentSoft.toArgb()
        val textPrimary = palette.textPrimary.toArgb()
        val textSecondary = palette.textSecondary.toArgb()
        val inputBg = palette.inputBg.toArgb()
        val borderColor = palette.surfaceBorder.toArgb()
        val elevated = palette.surfaceElevated.toArgb()

        val backdrop = FrameLayout(context).apply {
            setBackgroundColor(Color.parseColor("#A6000000"))
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setOnClickListener { dismissCurrentOverlayInternal() }
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            elevation = dp(16).toFloat()
            background = roundedDrawable(
                fillColor = cardBg,
                radiusPx = dp(24),
                strokeColor = accent,
                strokeWidthPx = dp(2)
            )
            setOnClickListener { /* Consume clicks inside modal */ }
        }

        val cardParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )

        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        headerRow.addView(createBadge(TargetPackages.displayName(payload.appPackage), appAccent, Color.WHITE))
        headerRow.addView(spacerHorizontal(8))
        headerRow.addView(createBadge("صيدة: ${payload.matchedKeyword}", accentSoft, accent))
        headerRow.addView(View(context).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
        headerRow.addView(createCloseButton(elevated, textSecondary) { dismissCurrentOverlayInternal() })
        card.addView(headerRow)
        card.addView(spacerVertical(12))

        card.addView(
            TextView(context).apply {
                text = payload.senderName.ifBlank { payload.groupName.ifBlank { "مرسل غير معروف" } }
                setTextColor(textPrimary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                typeface = Typeface.DEFAULT_BOLD
            }
        )

        if (payload.isGroupChat) {
            card.addView(spacerVertical(4))
            card.addView(
                TextView(context).apply {
                    text = "المجموعة: ${payload.groupName}"
                    setTextColor(accent)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                }
            )
        }

        card.addView(spacerVertical(10))

        val messageScroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            background = roundedDrawable(inputBg, dp(14), borderColor)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        messageScroll.addView(
            TextView(context).apply {
                text = payload.messageText
                setTextColor(textPrimary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
                maxLines = 8
            }
        )
        card.addView(messageScroll)
        card.addView(spacerVertical(12))

        val replyInput = createReplyEditText(payload.suggestedReply, inputBg, borderColor, textPrimary, textSecondary)
        card.addView(replyInput)
        card.addView(spacerVertical(10))

        card.addView(
            createActionButton(
                label = "إرسال رد مباشر",
                bgColor = accent,
                textColor = accentContrast,
                fullWidth = true
            ) {
                val replyText = replyInput.text?.toString()?.trim().orEmpty()
                handleSendQuickReply(payload, replyText)
            }
        )

        card.addView(spacerVertical(8))

        val secondaryRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        secondaryRow.addView(
            createActionButton(
                label = if (payload.isGroupChat) "فتح في الجروب" else "فتح الرسالة",
                bgColor = accent2,
                textColor = Color.WHITE,
                weight = 1.15f
            ) {
                dismissCurrentOverlayInternal()
                if (payload.isPreview) {
                    actionExecutor.showToast("معاينة: سيتم فتح المحادثة مباشرة")
                } else {
                    actionExecutor.openMessageDirectly(payload.huntId, payload.appPackage)
                }
            }
        )
        secondaryRow.addView(spacerHorizontal(6))
        secondaryRow.addView(
            createActionButton(
                label = "مراسلة خاص",
                bgColor = elevated,
                textColor = accent,
                borderColor = accent,
                weight = 1f
            ) {
                dismissCurrentOverlayInternal()
                if (payload.isPreview) {
                    actionExecutor.showToast("معاينة: سيتم فتح مراسلة خاص مع ${payload.senderName}")
                } else {
                    actionExecutor.openPrivateChat(payload.appPackage, payload.senderName)
                }
            }
        )
        secondaryRow.addView(spacerHorizontal(6))
        secondaryRow.addView(
            createActionButton(
                label = "نسخ",
                bgColor = elevated,
                textColor = textPrimary,
                borderColor = borderColor,
                weight = 0.65f
            ) {
                actionExecutor.copyToClipboard("رسالة الصيدة", payload.messageText)
                actionExecutor.showToast("تم نسخ الرسالة")
            }
        )

        card.addView(secondaryRow)
        backdrop.addView(card, cardParams)
        return backdrop
    }

    private fun handleSendQuickReply(payload: HuntAlertPayload, replyText: String) {
        if (replyText.isBlank()) {
            actionExecutor.showToast("اكتب نص الرد أولاً")
            return
        }
        dismissCurrentOverlayInternal()
        if (payload.isPreview) {
            actionExecutor.showToast("معاينة: تم إرسال الرد \"$replyText\"")
            return
        }
        ioScope.launch {
            val sent = actionExecutor.sendRemoteInputReplyByHuntId(payload.huntId, replyText)
            if (sent) {
                if (payload.huntId > 0L) {
                    repository.updateLogReplyStatus(payload.huntId, HuntStatus.REPLIED, replyText)
                }
                actionExecutor.showToast("تم إرسال الرد بنجاح")
            } else {
                actionExecutor.showToast("تعذر الإرسال المباشر — يمكنك فتح الرسالة للرد")
            }
        }
    }

    private fun createReplyEditText(
        prefill: String,
        inputBg: Int,
        borderColor: Int,
        textColor: Int,
        hintColor: Int
    ): EditText {
        return EditText(context).apply {
            setText(prefill)
            hint = "اكتب ردك السريع هنا..."
            setHintTextColor(hintColor)
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            maxLines = 3
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedDrawable(inputBg, dp(12), borderColor)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
    }

    private fun createBadge(text: String, bgColor: Int, fgColor: Int): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(fgColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(4), dp(8), dp(4))
            background = roundedDrawable(bgColor, dp(8))
        }
    }

    private fun createCloseButton(bgColor: Int, fgColor: Int, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = "✕"
            setTextColor(fgColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
            background = roundedDrawable(bgColor, dp(10))
            setOnClickListener { onClick() }
        }
    }

    private fun createActionButton(
        label: String,
        bgColor: Int,
        textColor: Int,
        borderColor: Int? = null,
        weight: Float = 0f,
        fullWidth: Boolean = false,
        onClick: () -> Unit
    ): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = roundedDrawable(bgColor, dp(12), borderColor)
            layoutParams = when {
                fullWidth -> LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                weight > 0f -> LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    weight
                )
                else -> LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            setOnClickListener { onClick() }
        }
    }

    private fun roundedDrawable(
        fillColor: Int,
        radiusPx: Int,
        strokeColor: Int? = null,
        strokeWidthPx: Int = dp(1)
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            cornerRadius = radiusPx.toFloat()
            if (strokeColor != null) {
                setStroke(strokeWidthPx, strokeColor)
            }
        }
    }

    private fun spacerVertical(dpValue: Int): View = View(context).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(dpValue))
    }

    private fun spacerHorizontal(dpValue: Int): View = View(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(dpValue), 1)
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
}
