# This include is for the common setting used to build TISDK images.  These images
# include both host and target side content. 
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COREBASE}/LICENSE;md5=4d92cd373abda3937c2bc47fbc49d690"

IMAGE_FSTYPES = "tar.gz wic.xz wic.bmap"

inherit rootfs_ipk
inherit image_types
inherit remove-net-rules
inherit core-image

IMAGE_LINGUAS = ""

COMPATIBLE_MACHINE = "bbb-printer"

# No "splash" (psplash with the Arago logo): bbb-splash draws the board
# splash image instead
IMAGE_FEATURES += "package-management"
IMAGE_FEATURES[type] = "list"

DISTRO_FEATURES:remove = " wayland"

# Set DTB filters for each machine.  Use "unknown" by default to avoid
# picking up DTB files for devices with not DTB support.
DTB_FILTER = "unknown"
DTB_FILTER_ti33x = "am335x"

TOOLCHAIN_SUFFIX = "-tisdk"

# U-Boot splash images (bbb-splash) in /boot of the wic boot partition
IMAGE_BOOT_FILES:append = " \
    splash.bmp;boot/splash.bmp \
    recovery_splash.bmp;boot/recovery_splash.bmp \
"
do_image_wic[depends] += "bbb-splash:do_deploy"

# Linux redraws the splash image on the LCD after the display driver
# cleared the U-Boot one (bbb-splash.service). No login prompt on the
# LCD console (tty1) over it: the console is on the serial port.
IMAGE_INSTALL += "bbb-splash"
bbb_mask_tty1_getty() {
	ln -sf /dev/null ${IMAGE_ROOTFS}${sysconfdir}/systemd/system/getty@tty1.service
}
ROOTFS_POSTPROCESS_COMMAND += "bbb_mask_tty1_getty"

# Only the board files on the boot partition: no Arago uEnv.txt (U-Boot
# never reads it, the boot uses extlinux.conf)
IMAGE_BOOT_FILES:remove = "uEnv.txt"

# Root password: BBB_ROOT_PASSWORD_HASH in conf/local.conf (empty: none)
inherit bbb-root-password

# Update files for the eMMC system: UPDATE partition, bbb-printer/ directory
inherit bbb-update-dir
BBB_UPDATE_SUBDIR = "bbb-printer"
BBB_UPDATE_FILES = " \
    ${IMAGE_LINK_NAME}.wic.xz \
    ${IMAGE_LINK_NAME}.tar.gz \
    MLO \
    u-boot.img \
    ${KERNEL_IMAGETYPE} \
    am335x-bbb-printer.dtb \
    modules-${MACHINE}.tgz \
    splash.bmp \
    recovery_splash.bmp \
"
do_bbb_update_dir[depends] += " \
    virtual/kernel:do_deploy \
    virtual/bootloader:do_deploy \
    bbb-splash:do_deploy \
"

# Base system and bbb-printer applications
IMAGE_INSTALL += "\
    packagegroup-core-boot \
    bbb-marlin \
    update-scripts \
    pru-firmware \
    udev-extraconf \
    dropbear \
    bbb-boot-health \
    update-scripts-pwrbtn \
"

# Qt GUI runtime (eglfs/linuxfb with tslib touchscreen input)
IMAGE_INSTALL += "\
    qtbase \
    qtbase-plugins \
    qtdeclarative \
    qtdeclarative-plugins \
    qtdeclarative-qmlplugins \
    qtsvg \
    qtsvg-plugins \
    liberation-fonts \
"

# Touchscreen and hardware tools
IMAGE_INSTALL += "\
    tslib-conf \
    tslib-calibrate \
    tslib-tests \
    evtest \
    i2c-tools \
"

# Qt optional modules
IMAGE_INSTALL += "\
    qt3d-qmlplugins \
    qtlocation-plugins \
    qtlocation-qmlplugins \
    qtmultimedia-plugins \
    qtmultimedia-qmlplugins \
"

# Shell and command-line utilities
IMAGE_INSTALL += "\
    bash \
    bc \
    procps \
    ncurses \
    ncurses-terminfo \
    ncurses-tools \
    curl \
"

# Storage and filesystems
IMAGE_INSTALL += "\
    e2fsprogs-tune2fs \
    util-linux-fdisk \
    util-linux-mkfs \
    util-linux-sfdisk \
    mmc-utils \
    nfs-utils-client \
"

# Networking
IMAGE_INSTALL += "\
    openssh-sftp-server \
    iptables \
    ethtool \
    softap-udhcpd-config \
    smcroute \
    ptpd \
    strongswan \
    switch-config \
"

# Security and crypto
IMAGE_INSTALL += "\
    openssl \
    openssl-misc \
    openssl-engines \
    cryptodev-module \
"

# Audio
IMAGE_INSTALL += "\
    alsa-utils \
    alsa-utils-aplay \
    alsa-utils-alsamixer \
    alsa-utils-aconnect \
    alsa-utils-iecset \
    alsa-utils-midi \
    alsa-utils-speakertest \
    alsa-server \
    pulseaudio \
    pulseaudio-server \
    pulseaudio-misc \
    pulseaudio-module-loopback \
"

# Graphics, video and multimedia
IMAGE_INSTALL += "\
    packagegroup-arago-gst \
    libgbm \
    libdrm-tests \
    fbset \
    freetype \
    jpeg-tools \
    v4l-utils \
    yavta \
"

# Hardware debug tools
IMAGE_INSTALL += "\
    input-utils \
    eventdump \
    devmem2 \
    rwmem \
    omapconf \
    pru-icss \
"

# Development and debugging
#IMAGE_INSTALL += "\
#    gdbserver \
#    strace \
#    perf \
#    trace-cmd \
#    packagegroup-core-tools-debug \
#    packagegroup-core-buildessential \
#"

# Benchmarks and tests
#IMAGE_INSTALL += "\
#    iozone3 \
#    lmbench \
#    nbench-byte \
#    ltp-ddt \
#"

# Arago distro extras and libraries
#IMAGE_INSTALL += "\
#    arago-feed-config \
#    arago-gpl-notice \
#    libpcre \
#"

RRECOMMENDS_${PN} += "\
    kernel-modules \
    "

export IMAGE_BASENAME = "bbb-printer-image"
