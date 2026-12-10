package com.emoodownloadmanager.emoo.desktop.ui.configurable.comon

import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.BooleanConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.DayOfWeekConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.DnsConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.EnumConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.FileChecksumConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.FloatConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.FolderConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.IntConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.LongConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.PerHostSettingsConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.ToggleableSpeedLimitConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.StringConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.ThemeConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.TimeConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.ProxyConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.SoundConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.SizeConfigurableRenderer
import com.emoodownloadmanager.emoo.shared.ui.configurable.CommonConfigurableRenderers

val CommonConfigurableRenderersForDesktop = CommonConfigurableRenderers(
    booleanConfigurableRenderer = BooleanConfigurableRenderer,
    dayOfWeekConfigurableRenderer = DayOfWeekConfigurableRenderer,
    fileChecksumConfigurableRenderer = FileChecksumConfigurableRenderer,
    floatConfigurableRenderer = FloatConfigurableRenderer,
    folderConfigurableRenderer = FolderConfigurableRenderer,
    intConfigurableRenderer = IntConfigurableRenderer,
    longConfigurableRenderer = LongConfigurableRenderer,
    perHostSettingsConfigurableRenderer = PerHostSettingsConfigurableRenderer,
    enumConfigurableRenderer = EnumConfigurableRenderer,
    sizeConfigurableRenderer = SizeConfigurableRenderer,
    toggleableSpeedLimitConfigurableRenderer = ToggleableSpeedLimitConfigurableRenderer,
    stringConfigurableRenderer = StringConfigurableRenderer,
    themeConfigurableRenderer = ThemeConfigurableRenderer,
    timeConfigurableRenderer = TimeConfigurableRenderer,
    proxyConfigurableRenderer = ProxyConfigurableRenderer,
    dnsConfigurableRenderer = DnsConfigurableRenderer,
    soundConfigurableRenderer = SoundConfigurableRenderer,
)
