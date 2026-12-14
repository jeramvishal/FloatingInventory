# FloatingInventory — GitHub build

This project includes a GitHub Actions workflow that attempts to build the Paper plugin with Java 25 and Gradle 9.2.1.

## Upload to GitHub
1. Create a new **public** or **private** repository named `FloatingInventory`.
2. Extract this ZIP on your PC.
3. Open the extracted `FloatingInventory` folder.
4. On the new GitHub repository, choose **Add file → Upload files**.
5. Upload the *contents* of the `FloatingInventory` folder, including the hidden `.github` folder. If your browser hides `.github`, enable hidden files in File Explorer or use GitHub's web editor to add `.github/workflows/build.yml`.
6. Commit the upload to the `main` branch.

## Download the JAR
1. Open the repository's **Actions** tab.
2. Select **Build FloatingInventory**.
3. Wait for the workflow to finish.
4. Open the successful run and download the `FloatingInventory-JAR` artifact.
5. Extract the downloaded artifact ZIP. It contains the `.jar` file.

## Important
This workflow compiles the current source; it does not prove the plugin works correctly in a live Paper 26.4 server. If the build fails, open the failed workflow and share the error log. Test the resulting JAR on a backup server first.
