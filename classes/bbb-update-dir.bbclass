# Collect the latest build of the files an image needs into one directory,
# ready to be copied as-is onto the recovery uSD UPDATE partition:
#
#   ${BBB_UPDATE_TOPDIR}/<BBB_UPDATE_SUBDIR>/
#
# bbb-printer-image -> bbb-printer/ (read by the update_*_emmc.sh, update_rootfs.sh,
#                                    update_emmc_image.sh scripts)
# bbb-recovery-sdcard -> recovery/  (read by the update_*_sd.sh, update_ramdisk.sh
#                                    scripts)
#
# BBB_UPDATE_FILES lists deploy directory files (symlinks are resolved), as
# "<file>" or "<file>;<name in the update directory>". The directory is
# recreated on every build, so it never holds stale files.

BBB_UPDATE_TOPDIR ?= "${TOPDIR}/update"
BBB_UPDATE_SUBDIR ?= "${PN}"
BBB_UPDATE_FILES ?= ""

do_bbb_update_dir() {
	dest="${BBB_UPDATE_TOPDIR}/${BBB_UPDATE_SUBDIR}"
	rm -rf "$dest"
	mkdir -p "$dest"
	for entry in ${BBB_UPDATE_FILES}; do
		src=${entry%%;*}
		name=${entry#*;}
		[ "$name" = "$entry" ] && name=$(basename "$src")
		[ -e "${DEPLOY_DIR_IMAGE}/$src" ] || bbfatal "${DEPLOY_DIR_IMAGE}/$src not found"
		cp -L "${DEPLOY_DIR_IMAGE}/$src" "$dest/$name"
	done
	(cd "$dest" && sha256sum * > SHA256SUMS)
	bbnote "Update files in $dest"
}

# Runs on every build (the deploy files may come from sstate)
addtask bbb_update_dir after do_image_complete before do_build
do_bbb_update_dir[nostamp] = "1"
do_bbb_update_dir[vardepsexclude] = "BBB_UPDATE_TOPDIR"
