package com.shashika.spacevault
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.UserManager

class AdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(c: Context, i: Intent) {
        val dpm = c.getSystemService(DevicePolicyManager::class.java)
        val a = ComponentName(c, AdminReceiver::class.java)
        dpm.setProfileName(a, "Secure Space")
        dpm.setScreenCaptureDisabled(a, true)
        dpm.addUserRestriction(a, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES)
        dpm.setProfileEnabled(a)
        c.startActivity(Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
