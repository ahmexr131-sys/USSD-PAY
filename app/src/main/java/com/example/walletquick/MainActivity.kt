package com.example.walletquick

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private data class PaymentOption(
        val wallet: String,
        val action: String,
        val template: String
    )

    private lateinit var phoneInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var formArea: LinearLayout
    private lateinit var callButton: TextView
    private var selectedOption: PaymentOption? = null

    private val callPermissionRequest = 4102

    private val ink = Color.rgb(24, 43, 58)
    private val muted = Color.rgb(105, 122, 137)
    private val accent = Color.rgb(8, 127, 140)
    private val page = Color.rgb(244, 247, 250)
    private val border = Color.rgb(222, 230, 236)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(page)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(dp(16), dp(12), dp(16), dp(24))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        scroll.addView(content, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        content.addView(buildHeader())
        content.addView(sectionLabel("اختر المحفظة وطريقة الدفع"), margins(top = 22, bottom = 10))

        content.addView(buildWalletCard(
            walletName = "جوال باي",
            detail = "الدفع من خلال محفظة جوال باي",
            color = Color.rgb(8, 127, 140),
            friendTemplate = "*268*1*{PHONE}*{AMOUNT}#",
            merchantTemplate = "*268*2*{PHONE}*{AMOUNT}#"
        ), margins(bottom = 12))

        content.addView(buildWalletCard(
            walletName = "بال باي",
            detail = "الدفع من خلال محفظة بال باي",
            color = Color.rgb(77, 93, 171),
            friendTemplate = "*370*1*1*{PHONE}*{AMOUNT}#",
            merchantTemplate = "*370*2*{PHONE}*{AMOUNT}#"
        ), margins(bottom = 16))

        formArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        formArea.addView(buildEmptyState())
        content.addView(formArea)

        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        ))
        setContentView(root)
    }

    private fun buildHeader(): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = rounded(Color.rgb(15, 55, 72), 24)
        }
        val badge = TextView(this).apply {
            text = "USSD  •  دفع سريع"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(dp(11), dp(6), dp(11), dp(6))
            background = rounded(Color.rgb(40, 91, 106), 30)
        }
        card.addView(badge, wrap())
        card.addView(TextView(this).apply {
            text = "المحفظة السريعة"
            textSize = 25f
            setTextColor(Color.WHITE)
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        }, margins(top = 12))
        card.addView(TextView(this).apply {
            text = "اختر الخدمة، أدخل رقم المستفيد والمبلغ، ثم ابدأ الاتصال."
            textSize = 14f
            setTextColor(Color.rgb(218, 232, 237))
        }, margins(top = 6))
        return card
    }

    private fun buildWalletCard(
        walletName: String,
        detail: String,
        color: Int,
        friendTemplate: String,
        merchantTemplate: String
    ): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(16), dp(15), dp(16), dp(16))
            background = rounded(Color.WHITE, 20, border)
        }
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val marker = View(this).apply {
            background = rounded(color, 8)
        }
        titleRow.addView(marker, LinearLayout.LayoutParams(dp(5), dp(38)))
        val titles = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        titles.addView(TextView(this).apply {
            text = walletName
            textSize = 18f
            setTextColor(ink)
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        })
        titles.addView(TextView(this).apply {
            text = detail
            textSize = 12f
            setTextColor(muted)
        }, margins(top = 2))
        titleRow.addView(titles, LinearLayout.LayoutParams(0, wrapContent(), 1f).apply {
            marginEnd = dp(10)
        })
        card.addView(titleRow)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val friend = actionButton("دفع لصديق", color) {
            selectOption(PaymentOption(walletName, "دفع لصديق", friendTemplate))
        }
        val merchant = actionButton("دفع لتاجر", color) {
            selectOption(PaymentOption(walletName, "دفع لتاجر", merchantTemplate))
        }
        actions.addView(friend, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
            marginEnd = dp(5)
        })
        actions.addView(merchant, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
            marginStart = dp(5)
        })
        card.addView(actions, margins(top = 14))
        return card
    }

    private fun buildEmptyState(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(24), dp(18), dp(24))
            background = rounded(Color.rgb(235, 242, 246), 18)
        }
        box.addView(TextView(this).apply {
            text = "اختر طريقة الدفع للمتابعة"
            textSize = 15f
            setTextColor(ink)
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
        })
        box.addView(TextView(this).apply {
            text = "ستظهر هنا خانات رقم الجوال والمبلغ."
            textSize = 13f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }, margins(top = 5))
        return box
    }

    private fun selectOption(option: PaymentOption) {
        selectedOption = option
        formArea.removeAllViews()

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(17), dp(18), dp(17), dp(18))
            background = rounded(Color.WHITE, 20, border)
        }
        card.addView(TextView(this).apply {
            text = "${option.wallet}  •  ${option.action}"
            textSize = 18f
            setTextColor(ink)
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        })
        card.addView(TextView(this).apply {
            text = "أدخل بيانات عملية الدفع"
            textSize = 13f
            setTextColor(muted)
        }, margins(top = 4, bottom = 16))

        card.addView(fieldLabel("رقم جوال المستفيد"))
        phoneInput = makeInput("مثال: 059XXXXXXX", InputType.TYPE_CLASS_PHONE)
        phoneInput.filters = arrayOf(InputFilter.LengthFilter(18))
        card.addView(phoneInput, margins(top = 7, bottom = 13))

        card.addView(fieldLabel("مبلغ التحويل"))
        amountInput = makeInput("أدخل المبلغ", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        amountInput.filters = arrayOf(InputFilter.LengthFilter(12))
        card.addView(amountInput, margins(top = 7, bottom = 14))

        callButton = TextView(this).apply {
            text = "اتصال وتنفيذ"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            minHeight = dp(54)
            background = rounded(accent, 15)
            isClickable = true
            isFocusable = true
            setOnClickListener { requestAndPlaceCall() }
        }
        card.addView(callButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(54)
        ))

        card.addView(TextView(this).apply {
            text = "سيبدأ الاتصال برمز USSD مباشرة. قد يعرض الهاتف اختيار الشريحة أو نافذة المحفظة. راجع المستفيد والمبلغ وأكمل التأكيد بنفسك داخل المحفظة."
            textSize = 12f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }, margins(top = 12))

        formArea.addView(card)
    }

    private fun requestAndPlaceCall() {
        val option = selectedOption ?: return
        val phone = normalizeDigits(phoneInput.text?.toString().orEmpty()).filter { it.isDigit() }
        val amount = normalizeAmount(amountInput.text?.toString().orEmpty())

        if (phone.length !in 7..15) {
            phoneInput.error = "أدخل رقم جوال صحيحاً"
            phoneInput.requestFocus()
            return
        }
        if (amount.isBlank() || !amount.matches(Regex("^[0-9]+([.][0-9]{1,2})?$")) || amount.toBigDecimalOrNull() == null || amount.toBigDecimal().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            amountInput.error = "أدخل مبلغاً صحيحاً أكبر من صفر"
            amountInput.requestFocus()
            return
        }

        val code = option.template
            .replace("{PHONE}", phone)
            .replace("{AMOUNT}", amount)

        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CALL_PHONE), callPermissionRequest)
            return
        }
        placeUssdCall(code)
    }

    private fun placeUssdCall(code: String) {
        try {
            val encoded = Uri.encode(code)
            val callIntent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$encoded")
            }
            startActivity(callIntent)
        } catch (e: SecurityException) {
            Toast.makeText(this, "لم يسمح الهاتف ببدء الاتصال. تحقق من صلاحية الاتصال.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "تعذر بدء اتصال USSD على هذا الهاتف.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Uses the platform permission callback for broad Android compatibility")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == callPermissionRequest) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                requestAndPlaceCall()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("صلاحية الاتصال مطلوبة")
                    .setMessage("يحتاج التطبيق إلى صلاحية الاتصال لبدء رمز USSD مباشرة. لن يجري التطبيق أي تحويل دون إكمال خطوات المحفظة وتأكيدها.")
                    .setPositiveButton("حسناً", null)
                    .show()
            }
        }
    }

    private fun normalizeDigits(value: String): String {
        val out = StringBuilder(value.length)
        value.forEach { ch ->
            val digit = when (ch) {
                in '\u0660'..'\u0669' -> ch.code - 0x0660 + 48
                in '\u06F0'..'\u06F9' -> ch.code - 0x06F0 + 48
                else -> ch.code
            }
            out.append(if (digit in 48..57) digit.toChar() else ch)
        }
        return out.toString()
    }

    private fun normalizeAmount(value: String): String {
        return normalizeDigits(value)
            .replace(',', '.')
            .replace("٫", ".")
            .filter { it.isDigit() || it == '.' }
            .let { raw ->
                val firstDot = raw.indexOf('.')
                if (firstDot < 0) raw else raw.substring(0, firstDot + 1) + raw.substring(firstDot + 1).replace(".", "")
            }
    }

    private fun makeInput(hintText: String, type: Int): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(ink)
            setHintTextColor(Color.rgb(148, 161, 172))
            inputType = type
            setSingleLine(true)
            gravity = Gravity.CENTER_VERTICAL or Gravity.RIGHT
            textDirection = View.TEXT_DIRECTION_LOCALE
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Color.rgb(248, 250, 252), 12, border)
        }
    }

    private fun fieldLabel(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 14f
        setTextColor(ink)
        setTypeface(Typeface.DEFAULT, Typeface.BOLD)
    }

    private fun sectionLabel(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 16f
        setTextColor(ink)
        setTypeface(Typeface.DEFAULT, Typeface.BOLD)
    }

    private fun actionButton(label: String, color: Int, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(color)
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            background = rounded(Color.WHITE, 12, color)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int? = null): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radius).toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun wrap(): LinearLayout.LayoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun wrapContent(): Int = LinearLayout.LayoutParams.WRAP_CONTENT

    private fun margins(
        top: Int = 0,
        bottom: Int = 0,
        start: Int = 0,
        end: Int = 0
    ): LinearLayout.LayoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = dp(top)
        bottomMargin = dp(bottom)
        marginStart = dp(start)
        marginEnd = dp(end)
    }
}
