set -eu
cd /state
case "$1" in
serve)
    rm -f trial
    # The gateway owns the lease even if Jenkins disappears.
    (while sleep 2; do
        if [ -L trial ] && [ "$(date +%s)" -ge "$(cat deadline)" ]; then rm -f trial; fi
    done) &
    exec nginx -g 'daemon off;' ;;
active)
    test ! -L trial
    if [ -L current ]; then readlink current; fi ;;
stage)
    test ! -L trial
    echo $(($(date +%s)+75)) > deadline
    ln -s "/sites/$2" trial ;;
confirm)
    test "$(readlink trial)" = "/sites/$2"
    test "$(date +%s)" -lt "$(cat deadline)"
    mv -Tf trial current ;;
cancel)
    if [ "$(readlink trial || true)" = "/sites/$2" ]; then rm trial; fi ;;
esac
