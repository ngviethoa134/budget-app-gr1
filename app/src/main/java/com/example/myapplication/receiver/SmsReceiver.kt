package com.example.myapplication.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.regex.Pattern

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val body = sms.displayMessageBody
                val sender = sms.displayOriginatingAddress ?: "Unknown"
                parseBankSms(context, body, sender)
            }
        }
    }

    private fun parseBankSms(context: Context, body: String, sender: String) {
        // Example Regex for various bank formats: -10.000d, +50,000 VND
        val pattern = Pattern.compile("([+-])?\\s?([\\d.,]+)\\s?(VND|d|\\$)", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(body)

        if (matcher.find()) {
            val sign = matcher.group(1) ?: "-"
            val amountStr = matcher.group(2)?.replace(".", "")?.replace(",", "") ?: "0"
            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val isExpense = sign == "-"

            val transaction = Transaction(
                title = "Auto: $sender",
                merchant = sender,
                amount = amount,
                category = "Bank",
                date = System.currentTimeMillis(),
                isExpense = isExpense,
                notes = body
            )

            val db = AppDatabase.getDatabase(context)
            CoroutineScope(Dispatchers.IO).launch {
                db.transactionDao().insertTransaction(transaction)
            }
        }
    }
}
