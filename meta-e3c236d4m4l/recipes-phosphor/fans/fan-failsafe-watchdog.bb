SUMMARY = "Recover phosphor-pid-control from a stale failsafe state"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = " \
    file://fan-failsafe-watchdog \
    file://fan-failsafe-watchdog.service \
    file://fan-failsafe-watchdog.timer \
    "

S = "${UNPACKDIR}"

inherit allarch systemd

SYSTEMD_SERVICE:${PN} = "fan-failsafe-watchdog.timer fan-failsafe-watchdog.service"
SYSTEMD_AUTO_ENABLE:${PN}:fan-failsafe-watchdog.service = "disable"

do_install() {
    install -d ${D}${libexecdir} ${D}${systemd_system_unitdir}
    install -m 0755 ${UNPACKDIR}/fan-failsafe-watchdog ${D}${libexecdir}/
    install -m 0644 ${UNPACKDIR}/fan-failsafe-watchdog.service \
        ${UNPACKDIR}/fan-failsafe-watchdog.timer ${D}${systemd_system_unitdir}/
}

RDEPENDS:${PN} = "phosphor-pid-control"
