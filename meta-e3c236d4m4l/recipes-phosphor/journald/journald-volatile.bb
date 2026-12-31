SUMMARY = "Keep the systemd journal in RAM"
DESCRIPTION = "journald drop-in for boards whose small read-write flash \
partition should not hold the journal."
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = "file://10-e3c236d4m4l-volatile.conf"

S = "${UNPACKDIR}"

inherit allarch

do_install() {
    install -d ${D}${systemd_unitdir}/journald.conf.d
    install -m 0644 ${UNPACKDIR}/10-e3c236d4m4l-volatile.conf \
        ${D}${systemd_unitdir}/journald.conf.d/
}

FILES:${PN} = "${systemd_unitdir}/journald.conf.d"
