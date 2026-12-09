package com.shashika.spacevault
import android.app.Activity
import android.os.Bundle
class ProvisionActivity : Activity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b); setResult(RESULT_OK); finish() }
}
