import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.ScanWithEmployee
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val scansDao = db.scansDao()
    private val _triggerAction = MutableLiveData<Boolean>()
    val triggerAction: LiveData<Boolean> get() = _triggerAction
    var employeeList: List<ScanWithEmployee> = emptyList()
    fun executeMethod() {
        _triggerAction.value = true
    }


    suspend fun getUsersCurrentlySignedIn(device: Int) {
        employeeList = emptyList()
        employeeList =  scansDao.getScansWithEmployeeByDevice(device)
    }
}
