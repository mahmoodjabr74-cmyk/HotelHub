@echo off
REM Creates the HotelHub git history (one feature branch per part, merged into main) and pushes it.
REM Usage:  git-setup.bat https://github.com/<your-user>/HotelHub.git
cd /d "%~dp0"
if exist .git (echo .git already exists - nothing to do. & exit /b 1)
if "%~1"=="" (echo Usage: git-setup.bat REPOSITORY_URL & exit /b 1)
git init -b main || exit /b 1

git add .gitignore README.md legacy-hotel payment-sdk rooms.txt src/main/java/com
git commit -m "Add starter material: legacy code, payment SDK, rooms.txt" || exit /b 1

call :feature domain-model "Add domain model, value objects, booking State pattern and exceptions" src/main/java/ps/najah/hotelhub/model src/main/java/ps/najah/hotelhub/state src/main/java/ps/najah/hotelhub/exception
call :feature pricing "Add pricing Strategy, extras Decorator and refund policies" src/main/java/ps/najah/hotelhub/pricing
call :feature payments "Add PaymentGateway Adapters for PayFast and GlobalPay" src/main/java/ps/najah/hotelhub/payment
call :feature room-factory "Add Factory Method room creation and rooms.txt loader" src/main/java/ps/najah/hotelhub/factory
call :feature events "Add Observer event bus and e-mail/SMS notifiers" src/main/java/ps/najah/hotelhub/event src/main/java/ps/najah/hotelhub/notification
call :feature services "Add repositories and application services" src/main/java/ps/najah/hotelhub/repository src/main/java/ps/najah/hotelhub/service
call :feature commands "Add receptionist Commands with multi-level undo/redo" src/main/java/ps/najah/hotelhub/command
call :feature console "Add composition root, console menus and acceptance runner" src/main/java/ps/najah/hotelhub/Main.java src/main/java/ps/najah/hotelhub/app src/main/java/ps/najah/hotelhub/ui src/main/java/ps/najah/hotelhub/acceptance hotelhub.properties pom.xml build.bat build.sh run.bat run.sh git-setup.bat git-setup.sh
call :feature docs "Add design document and UML diagrams" docs

git tag v1.0
git remote add origin %1
git push -u origin main
git push origin --all
git push origin v1.0
echo Done.
exit /b 0

:feature
set BR=feature/%~1
set MSG=%~2
git checkout -b %BR%
shift
shift
:addloop
if "%~1"=="" goto commit
if exist "%~1" git add "%~1"
shift
goto addloop
:commit
git commit -m "%MSG%"
git checkout main
git merge --no-ff %BR% -m "Merge %BR% into main"
exit /b 0
