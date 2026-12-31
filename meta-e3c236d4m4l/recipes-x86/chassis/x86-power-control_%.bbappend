FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI += " \
	file://0001-Allow-boards-without-button-POST-complete-GPIOs.patch \
	file://power-config-host0.json \
	"

do_install:append() {
	install -d  ${D}/${datadir}/${PN}
	install -m 0644 ${UNPACKDIR}/power-config-host0.json ${D}/${datadir}/${PN}
}
