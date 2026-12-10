import com.emoodownloadmanager.emoo.updateapplier.UpdateInstaller
import com.emoodownloadmanager.emoo.util.osfileutil.FileUtils
import java.io.File

class ApkInstaller(
    private val apkFile: File,
) : UpdateInstaller {
    override fun installUpdate() {
        FileUtils.openFile(apkFile)
    }
}
