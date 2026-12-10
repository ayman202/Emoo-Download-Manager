package com.emoodownloadmanager.emoo.shared.util.ui.icon

import com.emoodownloadmanager.emoo.resources.icons.EmooDMIcons
import com.emoodownloadmanager.emoo.resources.icons.*
import com.emoodownloadmanager.emoo.shared.util.ui.BaseMyColors
import com.emoodownloadmanager.emoo.util.compose.IconSource

object MyIcons : BaseMyColors() {
    override val appIcon = EmooDMIcons.AppIcon.asIconSource("appIcon", false)

    override val settings = EmooDMIcons.Settings.asIconSource("settings")
    override val flag = EmooDMIcons.Flag.asIconSource("flag")
    override val fast = EmooDMIcons.Fast.asIconSource("fast")
    override val flashlight = fast
    override val search = EmooDMIcons.Search.asIconSource("search")
    override val info = EmooDMIcons.Info.asIconSource("info")
    override val check = EmooDMIcons.Check.asIconSource("check")
    override val link = EmooDMIcons.AddLink.asIconSource("link")
    override val download = EmooDMIcons.DownSpeed.asIconSource("download")
    override val permission = EmooDMIcons.Permission.asIconSource("permission")

    override val windowMinimize = EmooDMIcons.WindowMinimize.asIconSource("windowMinimize")
    override val windowFloating = EmooDMIcons.WindowFloating.asIconSource("windowFloating")
    override val windowMaximize = EmooDMIcons.WindowMaximize.asIconSource("windowMaximize")
    override val windowClose = EmooDMIcons.WindowClose.asIconSource("windowClose")

    override val exit = EmooDMIcons.Exit.asIconSource("exit")
    override val edit = EmooDMIcons.Edit.asIconSource("edit")
    override val undo = EmooDMIcons.Undo.asIconSource("undo")

    override val openSource = EmooDMIcons.OpenSource.asIconSource("openSource")
    override val telegram = EmooDMIcons.Telegram.asIconSource("telegram", false)
    override val speaker = EmooDMIcons.Speaker.asIconSource("speaker")
    override val group = EmooDMIcons.Group.asIconSource("group")

    override val browserMozillaFirefox = EmooDMIcons.BrowserMozillaFirefox.asIconSource("browserMozillaFirefox", false)
    override val browserGoogleChrome = EmooDMIcons.BrowserGoogleChrome.asIconSource("browserGoogleChrome", false)
    override val browserMicrosoftEdge = EmooDMIcons.BrowserMicrosoftEdge.asIconSource("browserMicrosoftEdge", false)
    override val browserOpera = EmooDMIcons.BrowserOpera.asIconSource("browserOpera", false)

    override val next = EmooDMIcons.Next.asIconSource("next")
    override val back = EmooDMIcons.Back.asIconSource("back")
    override val up = EmooDMIcons.Up.asIconSource("up")
    override val down = EmooDMIcons.Down.asIconSource("down")

    override val activeCount = EmooDMIcons.List.asIconSource("activeCount")
    override val speed = EmooDMIcons.DownSpeed.asIconSource("speed")

    override val resume = EmooDMIcons.Resume.asIconSource("resume")
    override val pause = EmooDMIcons.Pause.asIconSource("pause")
    override val stop = EmooDMIcons.Stop.asIconSource("stop")

    override val queue = EmooDMIcons.Queue.asIconSource("queue")
    override val queueStart = EmooDMIcons.QueueStart.asIconSource("queueStart")
    override val queueStop = EmooDMIcons.QueueStop.asIconSource("queueStop")

    override val remove = EmooDMIcons.Delete.asIconSource("remove")
    override val clear = EmooDMIcons.Clear.asIconSource("clear")
    override val add = EmooDMIcons.Plus.asIconSource("add")
    override val minus = EmooDMIcons.Minus.asIconSource("minus")
    override val paste = EmooDMIcons.Clipboard.asIconSource("paste")

    override val copy = EmooDMIcons.Copy.asIconSource("copy")
    override val refresh = EmooDMIcons.Refresh.asIconSource("refresh")
    override val editFolder = EmooDMIcons.Folder.asIconSource("editFolder")

    override val share = EmooDMIcons.Share.asIconSource("share")
    override val file = EmooDMIcons.File.asIconSource("file")
    override val folder = EmooDMIcons.Folder.asIconSource("folder")
    override val folderFinished = EmooDMIcons.FolderFinished.asIconSource("folderFinished")
    override val folderUnfinished = EmooDMIcons.FolderUnfinished.asIconSource("folderUnfinished")

    override val fileOpen = file
    override val folderOpen = folder
    override val pictureFile = EmooDMIcons.FilePicture.asIconSource("pictureFile")
    override val musicFile = EmooDMIcons.FileMusic.asIconSource("musicFile")
    override val zipFile = EmooDMIcons.FileZip.asIconSource("zipFile")
    override val videoFile = EmooDMIcons.FileVideo.asIconSource("videoFile")
    override val applicationFile = EmooDMIcons.FileApplication.asIconSource("applicationFile")
    override val documentFile = EmooDMIcons.FileDocument.asIconSource("documentFile")
    override val otherFile = EmooDMIcons.FileUnknown.asIconSource("otherFile")

    override val lock = EmooDMIcons.Lock.asIconSource("lock")
    override val question = EmooDMIcons.QuestionMark.asIconSource("question")

    override val grip = EmooDMIcons.Grip.asIconSource("grip")
    override val sortUp = EmooDMIcons.Sort123.asIconSource("sortUp")
    override val sortDown = EmooDMIcons.Sort321.asIconSource("sortDown")
    override val verticalDirection = EmooDMIcons.VerticalDirection.asIconSource("verticalDirection")

    override val browserIntegration = EmooDMIcons.Earth.asIconSource("browserIntegration")
    override val appearance = EmooDMIcons.Colors.asIconSource("appearance")
    override val downloadEngine = EmooDMIcons.DownSpeed.asIconSource("downloadEngine")
    override val network = EmooDMIcons.Network.asIconSource("network")
    override val language = EmooDMIcons.Language.asIconSource("language")

    override val externalLink = EmooDMIcons.ExternalLink.asIconSource("externalLink")
    override val earth = EmooDMIcons.Earth.asIconSource("earth")
    override val hearth = EmooDMIcons.Hearth.asIconSource("hearth")
    override val dragAndDrop = EmooDMIcons.DragAndDrop.asIconSource("dragAndDrop")


    override val selectAll = EmooDMIcons.SelectAll.asIconSource("selectAll")
    override val selectInside = EmooDMIcons.SelectInside.asIconSource("selectInside")
    override val selectInvert = EmooDMIcons.SelectInvert.asIconSource("selectInvert")

    override val menu = EmooDMIcons.Menu.asIconSource("menu")

    override val close: IconSource = EmooDMIcons.Clear.asIconSource("close")

    override val data: IconSource = EmooDMIcons.Data.asIconSource("data")
    override val alphabet: IconSource = EmooDMIcons.Alphabet.asIconSource("alphabet")
    override val clock: IconSource = EmooDMIcons.Clock.asIconSource("clock")
    override val qrCode = applicationFile
}
