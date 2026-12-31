# e3c236d4m4l is an AST2400 with a 32MB flash and is space-constrained.  Drop
# features that are not essential to keep the image within the flash budget.
IMAGE_FEATURES:remove:e3c236d4m4l = " \
    obmc-webui \
    obmc-telemetry \
    obmc-fan-control \
    obmc-health-monitor \
    obmc-remote-logging-mgmt \
"
