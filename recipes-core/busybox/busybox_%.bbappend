FILESEXTRAPATHS:prepend := "${THISDIR}/busybox:"

# fbsplash applet, used by bbb-splash (eMMC system and recovery ramdisk)
SRC_URI:append:bbb-printer = " file://fbsplash.cfg"
