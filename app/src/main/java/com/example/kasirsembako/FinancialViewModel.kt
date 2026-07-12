package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class FinancialViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    
    val reportData = MutableLiveData<FinancialReport>()
    val chartData = MutableLiveData<List<DailyStats>>()
    val isLoading = MutableLiveData<Boolean>()

    fun loadReport(period: Period) {
        viewModelScope.launch {
            isLoading.postValue(true)
            val range = getRange(period)
            val start = range.first
            val end = range.second

            val data = withContext(Dispatchers.IO) {
                val trxDao = db.transactionDao()
                val purchaseDao = db.stockPurchaseDao()
                val debtDao = db.debtDao()

                FinancialReport(
                    revenue = trxDao.getTotalRevenue(start, end) ?: 0.0,
                    profit = trxDao.getTotalProfit(start, end) ?: 0.0,
                    costOfGoodsSold = trxDao.getTotalCostOfGoodsSold(start, end) ?: 0.0,
                    transactionCount = trxDao.getTransactionCount(start, end) ?: 0,
                    itemsSold = trxDao.getTotalItemsSold(start, end) ?: 0,
                    totalPiutang = debtDao.getTotalUnpaidDebt() ?: 0.0,
                    stockPurchaseValue = purchaseDao.getTotalPurchaseAmount(start, end) ?: 0.0
                )
            }
            reportData.postValue(data)
            
            // Load Chart Data (7 hari terakhir)
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -6)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val since = calendar.timeInMillis
            
            val dailyStats = withContext(Dispatchers.IO) {
                db.transactionDao().getDailyStats(since)
            }
            chartData.postValue(dailyStats)
            
            isLoading.postValue(false)
        }
    }

    private fun getRange(period: Period): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis
        
        return when (period) {
            Period.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val start = calendar.timeInMillis
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                val end = calendar.timeInMillis
                Pair(start, end)
            }
            Period.WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                val start = calendar.timeInMillis
                Pair(start, now)
            }
            Period.MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                val start = calendar.timeInMillis
                Pair(start, now)
            }
        }
    }

    enum class Period { TODAY, WEEK, MONTH }

    data class FinancialReport(
        val revenue: Double,
        val profit: Double,
        val costOfGoodsSold: Double,
        val transactionCount: Int,
        val itemsSold: Int,
        val totalPiutang: Double,
        val stockPurchaseValue: Double
    )
}
