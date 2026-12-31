# Allow local port forwarding (ssh -L), used to reach the KVM's VNC server on
# 127.0.0.1:5900.  Remote forwarding stays disabled (-k).
do_install:append:e3c236d4m4l() {
    sed -i 's/ -j\( \|"\)/\1/' ${D}${sysconfdir}/default/dropbear
    if grep -q -e ' -j' ${D}${sysconfdir}/default/dropbear; then
        bbfatal "dropbear: -j still set"
    fi
}
