package com.example.kasirsembako

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FinancialViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    
    val reportData = MutableLiveData<FinancialReport>()
    val chartData = MutableLiveData<List<DailyStats>>()
    val topProductsData = MutableLiveData<List<TopProduct>>()
    val peakHoursData = MutableLiveData<List<PeakHour>>()
    val isLoading = MutableLiveData<Boolean>()
    
    private var currentPeriod = Period.TODAY
    private val selectedCalendar = Calendar.getInstance()
    val currentLabel = MutableLiveData<String>()

    fun loadReport(period: Period) {
        currentPeriod = period
        selectedCalendar.timeInMillis = System.currentTimeMillis()
        refreshData()
    }

    fun navigate(direction: Int) {
        when (currentPeriod) {
            Period.TODAY -> selectedCalendar.add(Calendar.DAY_OF_YEAR, direction)
            Period.WEEK -> selectedCalendar.add(Calendar.WEEK_OF_YEAR, direction)
            Period.MONTH -> selectedCalendar.add(Calendar.MONTH, direction)
        }
        refreshData()
    }

    private fun refreshData() {
        viewModelScope.launch {
            isLoading.postValue(true)
            updateLabel()

            val range = getRange(currentPeriod)
            val start = range.first
            val end = range.second

            withContext(Dispatchers.IO) {
                val trxDao = db.transactionDao()
                val purchaseDao = db.stockPurchaseDao()
                val debtDao = db.debtDao()

                // 1. Load Statistik Ringkasan
                val data = FinancialReport(
                    revenue = trxDao.getTotalRevenue(start, end) ?: 0.0,
                    profit = trxDao.getTotalProfit(start, end) ?: 0.0,
                    costOfGoodsSold = trxDao.getTotalCostOfGoodsSold(start, end) ?: 0.0,
                    transactionCount = trxDao.getTransactionCount(start, end) ?: 0,
                    itemsSold = trxDao.getTotalItemsSold(start, end) ?: 0,
                    totalPiutang = debtDao.getTotalUnpaidDebt() ?: 0.0,
                    stockPurchaseValue = purchaseDao.getTotalPurchaseAmount(start, end) ?: 0.0
                )
                reportData.postValue(data)
                
                // 2. Load Top Products
                val topProducts = trxDao.getTopSellingProducts(start, end)
                topProductsData.postValue(topProducts)
                
                // 3. Load Grafik
                val dailyStats = trxDao.getDailyStats(start, end)
                chartData.postValue(dailyStats)

                // 4. Load Peak Hours
                val peakHours = trxDao.getPeakHours(start, end)
                peakHoursData.postValue(peakHours)
            }
            
            isLoading.postValue(false)
        }
    }

    private fun updateLabel() {
        val format = when (currentPeriod) {
            Period.TODAY -> SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            Period.WEEK -> {
                val cal = selectedCalendar.clone() as Calendar
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                val start = SimpleDateFormat("dd MMM", Locale("id", "ID")).format(cal.time)
                cal.add(Calendar.DAY_OF_WEEK, 6)
                val end = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(cal.time)
                currentLabel.postValue("$start - $end")
                return
            }
            Period.MONTH -> SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        }
        currentLabel.postValue(format.format(selectedCalendar.time))
    }

    private fun getRange(period: Period): Pair<Long, Long> {
        val cal = selectedCalendar.clone() as Calendar
        
        return when (period) {
            Period.TODAY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                val start = cal.timeInMillis
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                val end = cal.timeInMillis
                Pair(start, end)
            }
            Period.WEEK -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_WEEK, 6)
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                val end = cal.timeInMillis
                Pair(start, end)
            }
            Period.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                val start = cal.timeInMillis
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                val end = cal.timeInMillis
                Pair(start, end)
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
