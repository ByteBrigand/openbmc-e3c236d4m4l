FILESEXTRAPATHS:prepend:e3c236d4m4l := "${THISDIR}/${PN}:"

SRC_URI:append:e3c236d4m4l = " file://led-group-config.json"

do_install:append:e3c236d4m4l() {
    install -m 0644 ${UNPACKDIR}/led-group-config.json ${D}${datadir}/phosphor-led-manager/
}
