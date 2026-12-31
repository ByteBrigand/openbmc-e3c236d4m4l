SUMMARY = "Let's Encrypt certificate renewal for the BMC web server"
DESCRIPTION = "Runs acme.sh daily on the BMC to obtain and renew the HTTPS \
certificate with a DNS-01 challenge, and installs it through \
phosphor-certificate-manager."
LICENSE = "GPL-3.0-only"
LIC_FILES_CHKSUM = "file://LICENSE.md;md5=1ebbd3e34237af26da5dc08a4e440464"

SRC_URI = " \
    git://github.com/acmesh-official/acme.sh;protocol=https;nobranch=1 \
    file://acme-bmc-renew \
    file://acme-bmc.service \
    file://acme-bmc.timer \
    "
SRCREV = "807da6498377ee5e0cf43a78091f46f12dc59a89"

inherit allarch systemd

# Set these in local.conf or a site layer.  The package is only added to the
# image when ACME_BMC_DOMAIN is set.  ACME_BMC_DNS_API names an acme.sh dnsapi
# script that needs a single API token, passed in ACME_BMC_TOKEN_VAR.
ACME_BMC_DOMAIN ?= ""
ACME_BMC_EMAIL ?= ""
ACME_BMC_DNS_API ?= "dns_infomaniak"
ACME_BMC_TOKEN_VAR ?= "INFOMANIAK_API_TOKEN"
ACME_BMC_TOKEN_FILE ?= "/var/lib/acme/dns-token"

SYSTEMD_SERVICE:${PN} = "acme-bmc.timer acme-bmc.service"
SYSTEMD_AUTO_ENABLE:${PN}:acme-bmc.service = "disable"

do_install() {
    install -d ${D}${datadir}/acme.sh/dnsapi
    install -m 0755 ${S}/acme.sh ${D}${datadir}/acme.sh/
    install -m 0644 ${S}/dnsapi/${ACME_BMC_DNS_API}.sh ${D}${datadir}/acme.sh/dnsapi/

    install -d ${D}${libexecdir}/acme-bmc
    install -m 0755 ${UNPACKDIR}/acme-bmc-renew ${D}${libexecdir}/acme-bmc/renew

    install -d ${D}${sysconfdir}/default
    cat > ${D}${sysconfdir}/default/acme-bmc <<EOF
# Certificate settings for acme-bmc (Let's Encrypt via DNS-01).
DOMAIN="${ACME_BMC_DOMAIN}"
EMAIL="${ACME_BMC_EMAIL}"
DNS_API="${ACME_BMC_DNS_API}"
# The DNS API token: its variable name, and the file that holds it.  The
# token itself is not shipped in the image.
TOKEN_VAR="${ACME_BMC_TOKEN_VAR}"
TOKEN_FILE="${ACME_BMC_TOKEN_FILE}"
EOF
    chmod 0644 ${D}${sysconfdir}/default/acme-bmc

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/acme-bmc.service ${UNPACKDIR}/acme-bmc.timer \
        ${D}${systemd_system_unitdir}/
    sed -i 's,@TOKEN_FILE@,${ACME_BMC_TOKEN_FILE},' \
        ${D}${systemd_system_unitdir}/acme-bmc.service
}

RDEPENDS:${PN} = "curl openssl-bin"
FILES:${PN} += "${datadir}/acme.sh"
