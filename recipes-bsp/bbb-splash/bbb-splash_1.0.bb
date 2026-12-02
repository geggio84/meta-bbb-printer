SUMMARY = "Boot splash images for bbb-printer"
DESCRIPTION = "splash.bmp (normal boot) and recovery_splash.bmp (recovery \
boot) for the 480x272 LCD. U-Boot shows the BMPs: they are deployed and put \
in /boot of the boot (FAT) partition by the eMMC and recovery uSD wic images; \
U-Boot loads them from the eMMC and falls back to the uSD card. \
Linux then draws the same image again (the kernel display driver clears \
the U-Boot one): converted to PPM for busybox fbsplash, by bbb-splash.service \
on the eMMC system and by the recovery ramdisk init. \
Replace files/*.bmp with your images: 480x272, 16, 24 or 32 bpp \
uncompressed BMP (U-Boot centers smaller images, Linux draws them at the \
top left corner)."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
	file://splash.bmp \
	file://recovery_splash.bmp \
	file://bbb-splash \
	file://bbb-splash.service \
	"

S = "${WORKDIR}"

inherit deploy systemd

do_configure[noexec] = "1"

# BMP (uncompressed 16/24/32 bpp, BI_RGB or BI_BITFIELDS) to binary PPM
python do_compile() {
    import struct

    def bmp_to_ppm(src, dst):
        data = open(src, 'rb').read()
        if data[:2] != b'BM':
            bb.fatal('%s: not a BMP file' % src)
        offset = struct.unpack_from('<I', data, 10)[0]
        hsize, width, height, planes, bpp, comp = struct.unpack_from('<IiiHHI', data, 14)
        topdown = height < 0
        height = abs(height)
        if comp == 0:
            masks = {16: (0x7c00, 0x03e0, 0x001f),
                     24: (0xff0000, 0x00ff00, 0x0000ff),
                     32: (0xff0000, 0x00ff00, 0x0000ff)}.get(bpp)
        elif comp == 3 and bpp in (16, 32):
            masks = struct.unpack_from('<III', data, 54)
        else:
            masks = None
        if not masks:
            bb.fatal('%s: unsupported BMP (%d bpp, compression %d)' % (src, bpp, comp))

        def channel(mask):
            shift = (mask & -mask).bit_length() - 1
            return shift, mask >> shift

        chans = [channel(m) for m in masks]
        stride = (width * bpp // 8 + 3) & ~3
        out = bytearray()
        for y in range(height):
            row = y if topdown else height - 1 - y
            base = offset + row * stride
            for x in range(width):
                p = base + x * bpp // 8
                if bpp == 16:
                    v = struct.unpack_from('<H', data, p)[0]
                elif bpp == 24:
                    v = data[p] | data[p + 1] << 8 | data[p + 2] << 16
                else:
                    v = struct.unpack_from('<I', data, p)[0]
                for shift, maxv in chans:
                    out.append(((v >> shift) & maxv) * 255 // maxv)
        with open(dst, 'wb') as f:
            f.write(b'P6\n%d %d\n255\n' % (width, height))
            f.write(out)

    workdir = d.getVar('WORKDIR')
    for name in ('splash', 'recovery_splash'):
        bmp_to_ppm(os.path.join(workdir, name + '.bmp'),
                   os.path.join(workdir, name + '.ppm'))
}

do_install() {
	install -d ${D}${datadir}/bbb-splash ${D}${sbindir} ${D}${systemd_system_unitdir}
	install -m 0644 ${WORKDIR}/splash.ppm ${WORKDIR}/recovery_splash.ppm ${D}${datadir}/bbb-splash/
	install -m 0755 ${WORKDIR}/bbb-splash ${D}${sbindir}/
	install -m 0644 ${WORKDIR}/bbb-splash.service ${D}${systemd_system_unitdir}/
}

do_deploy() {
	install -m 0644 ${WORKDIR}/splash.bmp ${DEPLOYDIR}/
	install -m 0644 ${WORKDIR}/recovery_splash.bmp ${DEPLOYDIR}/
}
addtask deploy after do_install before do_build

# bbb-splash: eMMC system (splash.ppm + service)
# bbb-splash-recovery: recovery ramdisk (recovery_splash.ppm)
# bbb-splash-show: the bbb-splash script (busybox fbsplash)
PACKAGES = "${PN}-show ${PN}-recovery ${PN}"
FILES:${PN}-show = "${sbindir}/bbb-splash"
FILES:${PN}-recovery = "${datadir}/bbb-splash/recovery_splash.ppm"
FILES:${PN} = "${datadir}/bbb-splash/splash.ppm ${systemd_system_unitdir}"
RDEPENDS:${PN}-show = "busybox"
RDEPENDS:${PN}-recovery = "${PN}-show"
RDEPENDS:${PN} = "${PN}-show"

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "bbb-splash.service"

PACKAGE_ARCH = "${MACHINE_ARCH}"
COMPATIBLE_MACHINE = "bbb-printer"
