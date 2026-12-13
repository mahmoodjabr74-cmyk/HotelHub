#!/bin/sh
# Same as git-setup.bat for macOS/Linux.  Usage: ./git-setup.sh https://github.com/<your-user>/HotelHub.git
set -e
cd "$(dirname "$0")"
[ -d .git ] && { echo ".git already exists"; exit 1; }
[ -z "$1" ] && { echo "Usage: ./git-setup.sh REPOSITORY_URL"; exit 1; }
git init -b main
git add .gitignore README.md legacy-hotel payment-sdk rooms.txt src/main/java/com
git commit -m "Add starter material: legacy code, payment SDK, rooms.txt"
feature() {
  br="feature/$1"; msg="$2"; shift 2
  git checkout -b "$br"
  for p in "$@"; do [ -e "$p" ] && git add "$p"; done
  git commit -m "$msg"
  git checkout main
  git merge --no-ff "$br" -m "Merge $br into main"
}
feature domain-model "Add domain model, value objects, booking State pattern and exceptions" src/main/java/ps/najah/hotelhub/model src/main/java/ps/najah/hotelhub/state src/main/java/ps/najah/hotelhub/exception
feature pricing "Add pricing Strategy, extras Decorator and refund policies" src/main/java/ps/najah/hotelhub/pricing
feature payments "Add PaymentGateway Adapters for PayFast and GlobalPay" src/main/java/ps/najah/hotelhub/payment
feature room-factory "Add Factory Method room creation and rooms.txt loader" src/main/java/ps/najah/hotelhub/factory
feature events "Add Observer event bus and e-mail/SMS notifiers" src/main/java/ps/najah/hotelhub/event src/main/java/ps/najah/hotelhub/notification
feature services "Add repositories and application services" src/main/java/ps/najah/hotelhub/repository src/main/java/ps/najah/hotelhub/service
feature commands "Add receptionist Commands with multi-level undo/redo" src/main/java/ps/najah/hotelhub/command
feature console "Add composition root, console menus and acceptance runner" src/main/java/ps/najah/hotelhub/Main.java src/main/java/ps/najah/hotelhub/app src/main/java/ps/najah/hotelhub/ui src/main/java/ps/najah/hotelhub/acceptance hotelhub.properties pom.xml build.bat build.sh run.bat run.sh git-setup.bat git-setup.sh
feature docs "Add design document and UML diagrams" docs
git tag v1.0
git remote add origin "$1"
git push -u origin main
git push origin --all
git push origin v1.0
