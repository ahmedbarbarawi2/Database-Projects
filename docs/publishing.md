# Publish this repository

From the extracted Database-Projects directory, with Git and the GitHub CLI installed and signed in to the intended account:

```sh
git init -b main
git add .
git commit -m "feat: add Wardan restaurant database application with documentation and tests"
gh repo create ahmedbarbarawi2/Database-Projects --public --source=. --remote=origin --push
```

If you already created an empty repository with that name, replace the final command with:

```sh
git remote add origin https://github.com/ahmedbarbarawi2/Database-Projects.git
git push -u origin main
```
