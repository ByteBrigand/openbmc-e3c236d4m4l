# Only acme-bmc talks HTTPS through curl here; skip the extras to save flash.
PACKAGECONFIG:remove:e3c236d4m4l = "aws libidn libpsl"
