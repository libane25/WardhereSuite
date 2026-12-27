package com.wardhere.cloner

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val blockedPackages = listOf(
        "com.ubercab", "com.ubercab.eats", "com.ubercab.driver",
        "com.ubercab.driver.partner", "com.ubercab.fleet",
        "com.uber.restaurantmanager"
    )
    private lateinit var content: LinearLayout
    private val policy by lazy { getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager }
    private val admin by lazy { ComponentName(this, WardhereAdminReceiver::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) render()
    }

    private fun render() {
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Color.rgb(8, 12, 22))
        }
        scroll.addView(content)
        setContentView(scroll)

        text("WARDHERE", 14, Color.rgb(66, 165, 245), true)
        text("Cloner", 34, Color.WHITE, true)
        text("Work-profile edition · 3.0.0", 14, Color.LTGRAY, false)

        val isOwner = policy.isProfileOwnerApp(packageName)
        text(
            if (isOwner) "Work profile is active. Manage app visibility below."
            else "Create an Android work profile for a separate app space.",
            16, Color.WHITE, false
        )

        if (!isOwner) {
            button("Set up work profile") { provision() }
            text("Android will show its official setup flow. Follow the prompts. Existing device management may prevent another profile.", 13, Color.LTGRAY, false)
        } else {
            text("APP POLICY", 13, Color.rgb(66, 165, 245), true)
            text("Uber family: blocked in this work profile", 17, Color.WHITE, true)
            button("Apply Uber block") { applyBlock() }
            text("BankID and Swish are not on the denylist and are not hidden.", 14, Color.rgb(129, 199, 132), false)
            button("Open work-profile settings") {
                runCatching { startActivity(Intent("android.settings.MANAGED_PROFILE_SETTINGS")) }
                    .onFailure { status("Open Android Settings and select Work profile.") }
            }
        }

        text("IMPORTANT", 13, Color.rgb(255, 183, 77), true)
        text("This is not an embedded virtual Android engine. Apps must be installed separately inside the work profile. The policy hides listed Uber packages in the managed profile only; it does not delete personal apps or alter app data.", 13, Color.LTGRAY, false)
    }

    private fun provision() {
        val intent = Intent("android.app.action.PROVISION_MANAGED_PROFILE").apply {
            putExtra("android.app.extra.PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME", admin)
        }
        runCatching { startActivityForResult(intent, 1001) }
            .onFailure { status("Android could not start profile setup: " + it.message) }
    }

    private fun applyBlock() {
        if (!policy.isProfileOwnerApp(packageName)) {
            status("WardhereCloner must be the work-profile owner.")
            return
        }
        val result = blockedPackages.map { pkg ->
            val installed = runCatching { packageManager.getPackageInfo(pkg, 0) }.isSuccess
            if (!installed) "$pkg: not installed"
            else {
                val hidden = runCatching { policy.setApplicationHidden(admin, pkg, true) }.getOrDefault(false)
                "$pkg: " + if (hidden) "hidden" else "could not hide"
            }
        }
        status(result.joinToString("\n"))
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean) {
        val view = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 8, 0, 12)
        }
        content.addView(view, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun button(label: String, action: () -> Unit) {
        val view = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(21, 101, 192))
            setOnClickListener { action() }
        }
        content.addView(view, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 8, 0, 12)
        })
    }

    private fun status(message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("WardhereCloner")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
