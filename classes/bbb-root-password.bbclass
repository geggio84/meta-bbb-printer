# Root password of the bbb-printer images (eMMC system and recovery
# ramdisk), for the serial console login and ssh.
#
# BBB_ROOT_PASSWORD_HASH: crypt(3) hash of the root password, set in
# conf/local.conf. Empty (the default): root has no password. Create
# the hash with
#     openssl passwd -6 'the-password'
# and paste it in single quotes:
#     BBB_ROOT_PASSWORD_HASH = '$6$...'
BBB_ROOT_PASSWORD_HASH ??= ""

# Rebuild the image when the password changes
do_rootfs[vardeps] += "BBB_ROOT_PASSWORD_HASH"

bbb_set_root_password() {
	hash='${BBB_ROOT_PASSWORD_HASH}'
	[ -n "$hash" ] || return 0

	# The hash goes in /etc/shadow if the image has one (eMMC system),
	# else in /etc/passwd (recovery ramdisk)
	f=${IMAGE_ROOTFS}${sysconfdir}/shadow
	[ -f $f ] || f=${IMAGE_ROOTFS}${sysconfdir}/passwd
	grep -q '^root:' $f || bbfatal "no root entry in $f"
	sed -i "s|^root:[^:]*:|root:$hash:|" $f
}
ROOTFS_POSTPROCESS_COMMAND += "bbb_set_root_password"
