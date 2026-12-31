SUMMARY = "Publish the BMC's SSH host key fingerprints"
DESCRIPTION = "Generates a page served by bmcweb at / listing the SSH host \
key fingerprints and known_hosts lines, and adds an SSH banner that points \
users to it for host verification."
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = " \
    file://ssh-identity-generate \
    file://ssh-identity.service \
    file://ssh-identity.css \
    file://banner \
    file://10-banner.conf \
    "

S = "${UNPACKDIR}"

# Page title, and a comma-separated list of the names and addresses the BMC is
# reached at (used in the known_hosts lines; the hostname when empty).
SSH_IDENTITY_TITLE ?= "E3C236D4M-4L BMC"
SSH_IDENTITY_HOSTS ?= ""

inherit allarch systemd

SYSTEMD_SERVICE:${PN} = "ssh-identity.service"

do_install() {
    install -d ${D}${libexecdir}/ssh-identity
    install -m 0755 ${UNPACKDIR}/ssh-identity-generate ${D}${libexecdir}/ssh-identity/generate

    install -d ${D}${sysconfdir}/default
    cat > ${D}${sysconfdir}/default/ssh-identity <<EOF
TITLE="${SSH_IDENTITY_TITLE}"
SSH_HOSTS="${SSH_IDENTITY_HOSTS}"
EOF
    chmod 0644 ${D}${sysconfdir}/default/ssh-identity

    install -d ${D}${datadir}/ssh-identity
    install -m 0644 ${UNPACKDIR}/banner ${D}${datadir}/ssh-identity/banner

    # The page itself is generated into /run at boot so it never hits flash.
    install -d ${D}${datadir}/www
    install -m 0644 ${UNPACKDIR}/ssh-identity.css ${D}${datadir}/www/ssh-identity.css
    ln -sf /run/ssh-identity/index.html ${D}${datadir}/www/index.html

    install -d ${D}${systemd_system_unitdir}/dropbear@.service.d
    install -m 0644 ${UNPACKDIR}/ssh-identity.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/10-banner.conf \
        ${D}${systemd_system_unitdir}/dropbear@.service.d/
}

FILES:${PN} += " \
    ${datadir}/www \
    ${systemd_system_unitdir}/dropbear@.service.d \
    "

RDEPENDS:${PN} = "dropbear bmcweb"
