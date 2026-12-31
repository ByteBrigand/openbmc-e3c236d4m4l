SUMMARY = "Switch the host BIOS flash between the PCH and the BMC"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = "file://host-spi"

S = "${UNPACKDIR}"

inherit allarch

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/host-spi ${D}${sbindir}/
}

RDEPENDS:${PN} = "busybox"
