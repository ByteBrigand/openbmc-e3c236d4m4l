FILESEXTRAPATHS:prepend:e3c236d4m4l := "${THISDIR}/${PN}:"

# Power the host on whenever standby power returns.
SRC_URI:append:e3c236d4m4l = " file://power_restore.override.yml"
