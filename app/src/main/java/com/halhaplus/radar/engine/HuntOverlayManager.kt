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
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.preferences.FloatingSide
import com.halhaplus.radar.data.repository.RadarRepository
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
        autoDismissSec: Int
    ): Boolean {
        if (!PermissionUtils.canDrawOverlays(context)) {
            return false
        }

        mainHandler.post {
            dismissCurrentOverlayInternal()
            val view = when (mode) {
                AlertDisplayMode.CENTER_POPUP -> buildCenterPopupView(payload)
                else -> buildSideFloatingView(payload, floatingSide)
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
        side: FloatingSide
    ): View {
        val isWhatsApp = TargetPackages.isWhatsApp(payload.appPackage)
        val appAccent = if (isWhatsApp) Color.parseColor("#25D366") else Color.parseColor("#229ED9")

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
                    dp(20).toFloat(), dp(20).toFloat(),
                    0f, 0f,
                    0f, 0f,
                    dp(20).toFloat(), dp(20).toFloat()
                )
            } else {
                floatArrayOf(
                    0f, 0f,
                    dp(20).toFloat(), dp(20).toFloat(),
                    dp(20).toFloat(), dp(20).toFloat(),
                    0f, 0f
                )
            }

            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F5181B22"))
                cornerRadii = radii
                setStroke(dp(2), appAccent)
            }
        }

        // Top row: App badge + keyword + Close
        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        headerRow.addView(
            createBadge(TargetPackages.displayName(payload.appPackage), appAccent, Color.WHITE)
        )
        headerRow.addView(spacerHorizontal(6))
        headerRow.addView(
            createBadge("# ${payload.matchedKeyword}", Color.parseColor("#2610B981"), Color.parseColor("#10B981"))
        )
        headerRow.addView(
            View(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
            }
        )
        headerRow.addView(
            createCloseButton { dismissCurrentOverlayInternal() }
        )
        card.addView(headerRow)
        card.addView(spacerVertical(8))

        // Sender & group
        val senderView = TextView(context).apply {
            text = payload.senderName.ifBlank { payload.groupName.ifBlank { "مرسل غير معروف" } }
            setTextColor(Color.parseColor("#F9FAFB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        card.addView(senderView)

        if (payload.isGroupChat) {
            val groupView = TextView(context).apply {
                text = "في مجموعة: ${payload.groupName}"
                setTextColor(Color.parseColor("#9CA3AF"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            card.addView(groupView)
        }

        card.addView(spacerVertical(6))

        // Message body
        val messageView = TextView(context).apply {
            text = payload.messageText
            setTextColor(Color.parseColor("#E5E7EB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            maxLines = 4
            ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = roundedDrawable(Color.parseColor("#0F1115"), dp(10), Color.parseColor("#2D3342"))
        }
        card.addView(messageView)

        // Expandable quick reply container
        val replyContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val replyInput = createReplyEditText(payload.suggestedReply)
        replyContainer.addView(spacerVertical(8))
        replyContainer.addView(replyInput)
        replyContainer.addView(spacerVertical(6))
        replyContainer.addView(
            createActionButton(
                label = "إرسال الرد الآن",
                bgColor = Color.parseColor("#10B981"),
                textColor = Color.parseColor("#04261B"),
                fullWidth = true
            ) {
                val text = replyInput.text?.toString()?.trim().orEmpty()
                handleSendQuickReply(payload, text)
            }
        )
        card.addView(replyContainer)

        card.addView(spacerVertical(10))

        // Action buttons row
        val actionsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        actionsRow.addView(
            createActionButton(
                label = "فتح الرسالة",
                bgColor = Color.parseColor("#3B82F6"),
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
                bgColor = Color.parseColor("#10B981"),
                textColor = Color.parseColor("#04261B"),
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
                bgColor = Color.parseColor("#212631"),
                textColor = Color.parseColor("#F3F4F6"),
                borderColor = Color.parseColor("#374151"),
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

    private fun buildCenterPopupView(payload: HuntAlertPayload): View {
        val isWhatsApp = TargetPackages.isWhatsApp(payload.appPackage)
        val appAccent = if (isWhatsApp) Color.parseColor("#25D366") else Color.parseColor("#229ED9")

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
                fillColor = Color.parseColor("#181B22"),
                radiusPx = dp(22),
                strokeColor = Color.parseColor("#10B981"),
                strokeWidthPx = dp(2)
            )
            setOnClickListener { /* Consume clicks inside modal */ }
        }

        val cardParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )

        // Header
        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        headerRow.addView(
            createBadge(TargetPackages.displayName(payload.appPackage), appAccent, Color.WHITE)
        )
        headerRow.addView(spacerHorizontal(8))
        headerRow.addView(
            createBadge("صيدة: ${payload.matchedKeyword}", Color.parseColor("#2610B981"), Color.parseColor("#10B981"))
        )
        headerRow.addView(
            View(context).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) }
        )
        headerRow.addView(createCloseButton { dismissCurrentOverlayInternal() })
        card.addView(headerRow)
        card.addView(spacerVertical(12))

        // Sender & Group details
        card.addView(
            TextView(context).apply {
                text = payload.senderName.ifBlank { payload.groupName.ifBlank { "مرسل غير معروف" } }
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                typeface = Typeface.DEFAULT_BOLD
            }
        )

        if (payload.isGroupChat) {
            card.addView(spacerVertical(4))
            card.addView(
                TextView(context).apply {
                    text = "المجموعة: ${payload.groupName}"
                    setTextColor(Color.parseColor("#93C5FD"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                }
            )
        }

        card.addView(spacerVertical(10))

        // Scrollable message box
        val messageScroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            background = roundedDrawable(Color.parseColor("#0F1115"), dp(14), Color.parseColor("#2D3342"))
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        messageScroll.addView(
            TextView(context).apply {
                text = payload.messageText
                setTextColor(Color.parseColor("#F3F4F6"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
                maxLines = 8
            }
        )
        card.addView(messageScroll)
        card.addView(spacerVertical(12))

        // Quick reply editor
        val replyInput = createReplyEditText(payload.suggestedReply)
        card.addView(replyInput)
        card.addView(spacerVertical(10))

        // Primary Send Reply button
        card.addView(
            createActionButton(
                label = "إرسال رد مباشر",
                bgColor = Color.parseColor("#10B981"),
                textColor = Color.parseColor("#04261B"),
                fullWidth = true
            ) {
                val replyText = replyInput.text?.toString()?.trim().orEmpty()
                handleSendQuickReply(payload, replyText)
            }
        )

        card.addView(spacerVertical(8))

        // Secondary actions: Open directly + Private chat + Copy
        val secondaryRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        secondaryRow.addView(
            createActionButton(
                label = if (payload.isGroupChat) "فتح في الجروب" else "فتح الرسالة",
                bgColor = Color.parseColor("#3B82F6"),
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
                bgColor = Color.parseColor("#1F2937"),
                textColor = Color.parseColor("#34D399"),
                borderColor = Color.parseColor("#10B981"),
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
                bgColor = Color.parseColor("#212631"),
                textColor = Color.parseColor("#D1D5DB"),
                borderColor = Color.parseColor("#374151"),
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

    private fun createReplyEditText(prefill: String): EditText {
        return EditText(context).apply {
            setText(prefill)
            hint = "اكتب ردك السريع هنا..."
            setHintTextColor(Color.parseColor("#6B7280"))
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            maxLines = 3
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedDrawable(Color.parseColor("#0F1115"), dp(12), Color.parseColor("#374151"))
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

    private fun createCloseButton(onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = "✕"
            setTextColor(Color.parseColor("#9CA3AF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
            background = roundedDrawable(Color.parseColor("#212631"), dp(10))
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
