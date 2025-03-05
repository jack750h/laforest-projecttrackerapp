import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _triggerAction = MutableLiveData<Boolean>()
    val triggerAction: LiveData<Boolean> get() = _triggerAction

    fun executeMethod() {
        _triggerAction.value = true
    }


}
