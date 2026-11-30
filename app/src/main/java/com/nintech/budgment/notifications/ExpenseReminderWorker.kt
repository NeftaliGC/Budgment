package com.nintech.budgment.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nintech.budgment.data.local.dao.TransactionDao
import com.nintech.budgment.data.session.NotificationSettings
import com.nintech.budgment.data.session.SessionManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Reminds the user to log expenses every 12 hours (at reminderHour and reminderHour + 12).
 * Stays silent when something was already logged in the last 12 hours or when it runs at night.
 */
class ExpenseReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun transactionDao(): TransactionDao
        fun notificationSettings(): NotificationSettings
        fun sessionManager(): SessionManager
    }

    override suspend fun doWork(): Result {
        val deps = EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java)

        if (!deps.notificationSettings().preferences.first().expenseReminderEnabled) return Result.success()

        val now = Calendar.getInstance()
        if (now.get(Calendar.HOUR_OF_DAY) !in ALLOWED_HOURS) return Result.success()

        val userId = deps.sessionManager().currentUserId.first() ?: return Result.success()
        val since = now.timeInMillis - PERIOD_MILLIS
        if (deps.transactionDao().hasLoggedSince(userId, since)) return Result.success()

        ExpenseReminderNotifications.show(applicationContext)
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "expense_reminder"
        private const val PERIOD_HOURS = 12L
        private const val PERIOD_MILLIS = PERIOD_HOURS * 60 * 60 * 1000L
        /** Same range the user can pick in settings; nothing is shown outside it. */
        private val ALLOWED_HOURS = 6..22

        /** [replace] = true recalculates the schedule (use it when the hour changes). */
        fun schedule(context: Context, hour: Int, replace: Boolean) {
            val request = PeriodicWorkRequestBuilder<ExpenseReminderWorker>(PERIOD_HOURS, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMillis(hour), TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        }

        /** Time until the next slot: either [hour]:00 or [hour]:00 + 12 h, whichever comes first. */
        private fun initialDelayMillis(hour: Int): Long {
            val now = Calendar.getInstance()
            val target = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
            }
            var delay = target.timeInMillis - now.timeInMillis
            if (delay > PERIOD_MILLIS) delay -= PERIOD_MILLIS
            return delay
        }
    }
}