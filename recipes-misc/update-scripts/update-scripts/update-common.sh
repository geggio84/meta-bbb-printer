# Common helpers for the bbb-printer update scripts (sourced, not executed).
#
# Update files are read from the uSD partition labelled "UPDATE", from one
# directory per target (as produced by the build in build_*/update/):
#   bbb-printer/  eMMC system: update_emmc_image.sh, update_rootfs.sh,
#                 update_kernel_emmc.sh, update_u-boot_emmc.sh,
#                 update_splash_emmc.sh
#   recovery/     this uSD recovery card: update_kernel_sd.sh,
#                 update_u-boot_sd.sh, update_splash_sd.sh, update_ramdisk.sh
# In the recovery ramdisk that partition is exported to the PC as a USB drive on
# the OTG port: the PC copies the files, ejects the drive, then the script
# detaches it from USB, mounts it read-only, applies the update and
# re-exports it.

EMMC=/dev/mmcblk1
SD=/dev/mmcblk0
UPDATE_MNT=/media/update
TARGET_MNT=/media/target
TARGET2_MNT=/media/target2
EMMC_UPDATE_DIR=bbb-printer
SD_UPDATE_DIR=recovery

die() {
	echo "ERROR: $*" >&2
	exit 1
}

is_mounted() {
	grep -q " $1 " /proc/mounts
}

# Device of the running root filesystem ("rootfs"/"none" in the ramdisk)
root_dev() {
	awk '$2 == "/" { dev = $1 } END { print dev }' /proc/mounts
}

running_from_emmc() {
	case "$(root_dev)" in
	${EMMC}p*|/dev/root) return 0 ;;
	esac
	return 1
}

# Refuse to rewrite the eMMC system we are running from
require_recovery() {
	running_from_emmc && die "running from the eMMC system: boot the uSD recovery to do this"
	return 0
}

update_dev() {
	blkid 2>/dev/null | grep 'LABEL="UPDATE"' | cut -d: -f1 | head -n 1
}

# update_open <directory>: mount the update storage read-only, taking it
# away from the PC, and read the update files from <directory> in it
# ($EMMC_UPDATE_DIR or $SD_UPDATE_DIR), set in UPDATE_DIR.
update_open() {
	UPDATE_DIR=$UPDATE_MNT/$1
	UPDATE_DEV=$(update_dev)
	[ -n "$UPDATE_DEV" ] || die "no partition labelled UPDATE found (is the recovery uSD card inserted?)"
	command -v usb-gadget >/dev/null && usb-gadget detach
	mkdir -p $UPDATE_MNT
	if ! mount -o ro "$UPDATE_DEV" $UPDATE_MNT; then
		command -v usb-gadget >/dev/null && usb-gadget attach
		die "cannot mount $UPDATE_DEV"
	fi
	trap update_close EXIT
	[ -d "$UPDATE_DIR" ] || die "no $1/ directory on the USB drive"
}

# Unmount everything and give the update storage back to the PC
update_close() {
	cd /
	sync
	for m in $TARGET2_MNT $TARGET_MNT $UPDATE_MNT; do
		is_mounted $m && umount $m
	done
	command -v usb-gadget >/dev/null && usb-gadget attach
}

# Newest file in the update directory matching the given pattern(s).
# Prints its full path, nothing if there is none.
find_update() {
	f=$(cd "$UPDATE_DIR" && ls -t $@ 2>/dev/null | head -n 1)
	[ -n "$f" ] && echo "$UPDATE_DIR/$f"
}

# Like find_update, but fail if missing.
need_update() {
	f=$(find_update "$@")
	[ -n "$f" ] || die "$* not found in ${UPDATE_DIR#$UPDATE_MNT/}/ on the USB drive"
	echo "$f"
}

# mount_target <device> [mountpoint]
mount_target() {
	mp=${2:-$TARGET_MNT}
	mkdir -p $mp
	mount "$1" $mp || die "cannot mount $1"
}

# grow_rootfs <disk>: grow partition 2 (rootfs, the last one) to the end
# of the disk and its ext4 filesystem to the whole partition. The wic image
# rootfs is only as big as its content. Not fatal: the system boots anyway.
grow_rootfs() {
	disk=$1
	part=${disk}p2
	command -v sfdisk >/dev/null && command -v resize2fs >/dev/null || {
		echo "WARNING: sfdisk/resize2fs missing, rootfs not resized" >&2
		return 0
	}
	is_mounted $part && umount $part
	echo "Growing $part to the end of $disk..."
	echo ', +' | sfdisk -q -N 2 $disk || {
		echo "WARNING: growing $part failed" >&2
		return 0
	}
	# sfdisk makes the kernel re-read the partition table (disk not in use)
	sleep 1
	e2fsck -f -p $part
	[ $? -le 1 ] || { echo "WARNING: e2fsck $part failed, not resizing" >&2; return 0; }
	resize2fs $part || echo "WARNING: resize2fs $part failed" >&2
	return 0
}

# Mark the eMMC system as good again: U-Boot boots it on next reset
reset_bootcount() {
	command -v bootcount >/dev/null && bootcount reset
}

finish() {
	sync
	echo "Done."
}
