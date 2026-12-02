# Kernel for bbb-printer: BeagleBoard.org kernel (meta-beagle) + board patches

COMPATIBLE_MACHINE:bbb-printer = "bbb-printer"

# Fork of beagleboard/linux; branch v6.12.34-ti-arm32-r12 == upstream SRCREV
KERNEL_GIT_URI:bbb-printer = "git://github.com/geggio84/linux-bb.org.git"

# Our directory is searched first, so its "defconfig" (pointing at the
# in-tree bbb_printer_defconfig added by patch 0005) overrides meta-beagle's.
FILESEXTRAPATHS:prepend:bbb-printer := "${THISDIR}/${PN}:"

SRC_URI:append:bbb-printer = " \
    file://0001-spi-spidev-add-compatible-for-bbb-printer-stepper-dr.patch \
    file://0002-w1-therm-add-default_resolution-module-parameter.patch \
    file://0003-Input-tps65218-pwrbutton-optionally-report-AC-power-.patch \
    file://0004-ARM-dts-am335x-add-BeagleBone-Black-3D-printer-board.patch \
    file://0005-ARM-configs-add-bbb_printer_defconfig.patch \
    file://0006-ARM-dts-am335x-bbb-printer-add-PRU0-RPMsg-vring-inte.patch \
    file://0007-ARM-dts-am335x-bbb-printer-disable-I2C2.patch \
    file://0008-ARM-configs-bbb_printer-disable-the-software-watchdo.patch \
    file://0009-ARM-dts-am335x-bbb-printer-turn-the-backlight-on-at-probe.patch \
    file://0010-ARM-configs-bbb_printer-disable-the-boot-logo.patch \
"

# Build only the board device tree (machine KERNEL_DEVICETREE): drop the
# BeagleBone cape overlays meta-beagle appends, the board does not use them.
KERNEL_DEVICETREE:remove:bbb-printer = " \
    ti/omap/BB-ADC-00A0.dtbo \
    ti/omap/BB-BBBW-WL1835-00A0.dtbo \
    ti/omap/BB-BBGG-WL1835-00A0.dtbo \
    ti/omap/BB-BBGW-WL1835-00A0.dtbo \
    ti/omap/BB-BONE-4D5R-01-00A1.dtbo \
    ti/omap/BB-BONE-eMMC1-01-00A0.dtbo \
    ti/omap/BB-BONE-LCD4-01-00A1.dtbo \
    ti/omap/BB-BONE-NH7C-01-A0.dtbo \
    ti/omap/BB-CAPE-DISP-CT4-00A0.dtbo \
    ti/omap/BB-HDMI-TDA998x-00A0.dtbo \
    ti/omap/BB-I2C1-MCP7940X-00A0.dtbo \
    ti/omap/BB-I2C1-RTC-DS3231.dtbo \
    ti/omap/BB-I2C1-RTC-PCF8563.dtbo \
    ti/omap/BB-I2C2-BME680.dtbo \
    ti/omap/BB-I2C2-MPU6050.dtbo \
    ti/omap/BB-LCD-ADAFRUIT-24-SPI1-00A0.dtbo \
    ti/omap/BB-NHDMI-TDA998x-00A0.dtbo \
    ti/omap/BBORG_COMMS-00A2.dtbo \
    ti/omap/BBORG_FAN-A000.dtbo \
    ti/omap/BBORG_RELAY-00A2.dtbo \
    ti/omap/BB-SPIDEV0-00A0.dtbo \
    ti/omap/BB-SPIDEV1-00A0.dtbo \
    ti/omap/BB-UART1-00A0.dtbo \
    ti/omap/BB-UART2-00A0.dtbo \
    ti/omap/BB-UART4-00A0.dtbo \
    ti/omap/BB-W1-P9.12-00A0.dtbo \
    ti/omap/BONE-ADC.dtbo \
    ti/omap/M-BB-BBG-00A0.dtbo \
    ti/omap/M-BB-BBGG-00A0.dtbo \
    ti/omap/PB-MIKROBUS-0.dtbo \
    ti/omap/PB-MIKROBUS-1.dtbo \
"

# No kernel image in the rootfs /boot: kernel-base (pulled in by every
# kernel module) recommends it, but U-Boot boots the zImage on the boot
# partition.
RRECOMMENDS:${KERNEL_PACKAGE_NAME}-base:bbb-printer = ""
