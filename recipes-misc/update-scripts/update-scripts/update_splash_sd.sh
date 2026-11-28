#!/bin/sh
# Update the recovery uSD U-Boot splash images.
. /usr/share/update-scripts/update-common.sh
update_open $SD_UPDATE_DIR

files=""
for f in splash.bmp recovery_splash.bmp; do
	[ -f $UPDATE_DIR/$f ] && files="$files $UPDATE_DIR/$f"
done
[ -n "$files" ] || die "no splash.bmp or recovery_splash.bmp in $SD_UPDATE_DIR/ on the USB drive"
mount_target ${SD}p1
mkdir -p $TARGET_MNT/boot
cp $files $TARGET_MNT/boot/ || die "copying splash failed"
finish
