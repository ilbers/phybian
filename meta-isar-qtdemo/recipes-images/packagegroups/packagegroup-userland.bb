inherit dpkg-raw

DESCRIPTION = "Userland softwareservices found in all Phytec BSPs"

DEBIAN_DEPENDS = " \
    gdbserver, \
    strace, \
    openssh-server, \
    openssh-sftp-server, \
    rsync, \
    htop, \
    kbd, \
    console-data, \
"

DEBIAN_DEPENDS_append_debian-bullseye = " \
    crda, \
"

DEBIAN_DEPENDS_append_ubuntu-focal = " \
    crda, \
"
