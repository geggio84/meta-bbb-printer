SUMMARY = "bbb-printer recovery uSD card image"
DESCRIPTION = "wic image for the recovery uSD card: bootloader, kernel, \
device tree and ramdisk-bbb recovery initramfs, plus an empty UPDATE \
partition for the update files. U-Boot boots it after 3 failed eMMC boots, \
when booting from uSD (S2) or with the front button held at power on."
LICENSE = "MIT"

# The card content comes from the deploy directory (bootimg-partition),
# the rootfs of this image is not used.
PACKAGE_INSTALL = ""
IMAGE_FEATURES = ""
IMAGE_LINGUAS = ""

IMAGE_FSTYPES = "wic.xz wic.bmap"
WKS_FILE = "bbb-recovery-sd.wks"

IMAGE_BOOT_FILES = " \
    MLO \
    u-boot.img \
    ${KERNEL_IMAGETYPE};boot/${KERNEL_IMAGETYPE} \
    am335x-bbb-printer.dtb;boot/am335x-bbb-printer.dtb \
    ramdisk-bbb-${MACHINE}.cpio.gz;boot/ramdisk-bbb.gz \
    splash.bmp;boot/splash.bmp \
    recovery_splash.bmp;boot/recovery_splash.bmp \
"

inherit core-image

do_image_wic[depends] += " \
    ramdisk-bbb:do_image_complete \
    virtual/kernel:do_deploy \
    virtual/bootloader:do_deploy \
    bbb-splash:do_deploy \
"

COMPATIBLE_MACHINE = "bbb-printer"

# Update files for this recovery card: UPDATE partition, recovery/
# directory. The card wic image (+ bmap) is for writing a new card on the PC.
inherit bbb-update-dir
BBB_UPDATE_SUBDIR = "recovery"
BBB_UPDATE_FILES = " \
    MLO \
    u-boot.img \
    ${KERNEL_IMAGETYPE} \
    am335x-bbb-printer.dtb \
    ramdisk-bbb-${MACHINE}.cpio.gz \
    splash.bmp \
    recovery_splash.bmp \
    ${IMAGE_LINK_NAME}.wic.xz \
    ${IMAGE_LINK_NAME}.wic.bmap \
"
do_bbb_update_dir[depends] += " \
    ramdisk-bbb:do_image_complete \
    virtual/kernel:do_deploy \
    virtual/bootloader:do_deploy \
    bbb-splash:do_deploy \
"
