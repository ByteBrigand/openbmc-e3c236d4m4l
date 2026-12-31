FILESEXTRAPATHS:prepend:e3c236d4m4l := "${THISDIR}/${PN}:"

# e3c236d4m4l doesn't have the space/budget for gpio-presence
PACKAGECONFIG:remove:e3c236d4m4l = "gpio-presence"

SRC_URI:append:e3c236d4m4l = " \
    file://e3c236d4m4l.json \
    file://10-e3c236d4m4l-no-cache.conf \
    "

do_install:append:e3c236d4m4l() {
    # this device doesn't have enough space for all configs
    find ${D}${datadir}/${BPN}/configurations \
        -mindepth 1 -maxdepth 1 \
        -type d \
        -not -name "asrock" \
        -exec rm -rf {} +
    install -d ${D}${datadir}/${BPN}/configurations/asrock
    install -m 0444 ${UNPACKDIR}/e3c236d4m4l.json \
        ${D}${datadir}/${BPN}/configurations/asrock/
    install -d ${D}${systemd_system_unitdir}/xyz.openbmc_project.EntityManager.service.d
    install -m 0644 ${UNPACKDIR}/10-e3c236d4m4l-no-cache.conf \
        ${D}${systemd_system_unitdir}/xyz.openbmc_project.EntityManager.service.d/
}

FILES:${PN}:append:e3c236d4m4l = " ${systemd_system_unitdir}/xyz.openbmc_project.EntityManager.service.d"
