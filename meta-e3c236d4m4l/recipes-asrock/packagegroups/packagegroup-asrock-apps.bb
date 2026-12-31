SUMMARY = "OpenBMC for ASRock - Applications"
PR = "r1"

inherit packagegroup

PROVIDES = "${PACKAGES}"
PACKAGES = " \
	${PN}-flash \
	${PN}-system \
	"

PROVIDES += "virtual/obmc-flash-mgmt"
PROVIDES += "virtual/obmc-system-mgmt"

RPROVIDES:${PN}-flash += "virtual-obmc-flash-mgmt"
RPROVIDES:${PN}-system += "virtual-obmc-system-mgmt"

# Host BIOS access from the BMC is manual for now (host-spi in -system).
SUMMARY:${PN}-flash = "ASRock Flash"
RDEPENDS:${PN}-flash = ""

SUMMARY:${PN}-system = "ASRock System"
RDEPENDS:${PN}-system = " \
	${@'acme-bmc' if d.getVar('ACME_BMC_DOMAIN') else ''} \
	fan-failsafe-watchdog \
	host-spi \
	journald-volatile \
	phosphor-host-postd \
	phosphor-pid-control \
	phosphor-post-code-manager \
	phosphor-software-manager \
	ssh-identity \
	"
