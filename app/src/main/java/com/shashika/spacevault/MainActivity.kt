package com.shashika.spacevault
import android.app.Activity
import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.WindowManager
import android.widget.*

class MainActivity : Activity() {
    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName
    private lateinit var root: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        dpm = getSystemService(DevicePolicyManager::class.java)
        admin = ComponentName(this, AdminReceiver::class.java)
        val kg = getSystemService(KeyguardManager::class.java)
        if (!kg.isDeviceSecure) { toast("Set a screen lock first"); finish(); return }
        startActivityForResult(kg.createConfirmDeviceCredentialIntent("SpaceVault", "Confirm it's you"), 1)
    }

    override fun onActivityResult(req: Int, res: Int, d: Intent?) {
        if (req == 1 && res != RESULT_OK) finish() else build()
    }

    private fun build() {
        val sv = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0F1220")) }
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48) }
        sv.addView(root); setContentView(sv)
        text("SpaceVault", 28f, "#FFFFFF")
        if (dpm.isProfileOwnerApp(packageName)) insideSpace() else outsideSpace()
    }

    private fun outsideSpace() {
        text("Creates a real Android work profile: a separate, encrypted space with its own Google account and Play services, so sign-in verification works.", 14f, "#AAB0C5")
        btn("Create secure space") {
            val i = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
                .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, admin)
            try { startActivityForResult(i, 2) } catch (e: Exception) { toast("This phone blocks work profiles") }
        }
    }

    private fun insideSpace() {
        text("Secure Space active", 14f, "#6EE7B7")
        btn("1. Enable Google services") {
            listOf("com.android.vending", "com.google.android.gms", "com.google.android.gsf").forEach {
                try { dpm.enableSystemApp(admin, it) } catch (_: Exception) {}
            }
            toast("Now open Play Store here and add your Google account")
        }
        val et = EditText(this).apply { hint = "Game package name"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY) }
        root.addView(et)
        btn("2. Clone app into this space") {
            val p = et.text.toString().trim()
            toast(if (p.isNotEmpty() && dpm.installExistingPackage(admin, p)) "Cloned" else "Failed: install it on the main profile first")
            build()
        }
        text("Apps in this space", 16f, "#FFFFFF")
        val q = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        packageManager.queryIntentActivities(q, 0).filter { it.activityInfo.packageName != packageName }.forEach { r ->
            btn(r.loadLabel(packageManager).toString()) {
                startActivity(packageManager.getLaunchIntentForPackage(r.activityInfo.packageName))
            }
        }
    }

    private fun text(t: String, size: Float, color: String) = root.addView(TextView(this).apply {
        text = t; textSize = size; setTextColor(Color.parseColor(color)); setPadding(0, 16, 0, 16)
    })

    private fun btn(t: String, onClick: () -> Unit) = root.addView(Button(this).apply {
        text = t; setTextColor(Color.WHITE); isAllCaps = false
        background = GradientDrawable().apply { cornerRadius = 40f; setColor(Color.parseColor("#4F46E5")) }
        setOnClickListener { onClick() }
    })

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()
}
