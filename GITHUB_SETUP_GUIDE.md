# Steps to Push Database Crawler Project to GitHub

## Prerequisites
- GitHub account created
- Git installed on your Mac (check with `git --version`)

---

## Step 1: Initialize Git Repository (if not already done)

Open terminal in your project directory and run:

```bash
cd /Users/aadityaajitgaikwad/Desktop/database-crawler

# Check if git is already initialized
git status

# If not initialized, run:
git init
```

---

## Step 2: Configure Git (First Time Setup Only)

If you haven't configured Git before:

```bash
# Set your name and email (use your GitHub email)
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"

# Verify configuration
git config --list
```

---

## Step 3: Create Repository on GitHub

1. Go to **https://github.com**
2. Click the **"+"** icon (top right) → **"New repository"**
3. Fill in details:
   - **Repository name:** `database-schema-crawler`
   - **Description:** "A Spring Boot REST API that automatically extracts and analyzes database metadata from MySQL/MariaDB databases"
   - **Visibility:** Choose **Public** or **Private**
   - **DON'T** initialize with README, .gitignore, or license (we already have these)
4. Click **"Create repository"**

---

## Step 4: Add All Files to Git

```bash
# Check current status
git status

# Add all files to staging area
git add .

# Verify what will be committed
git status

# You should see files in green (staged for commit)
```

---

## Step 5: Create Initial Commit

```bash
# Commit with a descriptive message
git commit -m "Initial commit: Database Schema Crawler Spring Boot application"

# Verify commit
git log --oneline
```

---

## Step 6: Connect to GitHub Repository

Replace `YOUR_USERNAME` with your actual GitHub username:

```bash
# Add remote repository
git remote add origin https://github.com/YOUR_USERNAME/database-schema-crawler.git

# Verify remote
git remote -v
```

**Example:**
```bash
git remote add origin https://github.com/aadityaajitgaikwad/database-schema-crawler.git
```

---

## Step 7: Push to GitHub

### Option A: Using HTTPS (Recommended for beginners)

```bash
# Push to main branch
git push -u origin main
```

**Note:** You'll be prompted for GitHub credentials. Since GitHub deprecated password authentication, you need to use a **Personal Access Token (PAT)**.

#### How to Create GitHub Personal Access Token:
1. Go to GitHub → **Settings** → **Developer settings** → **Personal access tokens** → **Tokens (classic)**
2. Click **"Generate new token"** → **"Generate new token (classic)"**
3. Set token name: `Git CLI Access`
4. Select scopes: Check **`repo`** (gives full access to repositories)
5. Click **"Generate token"**
6. **COPY THE TOKEN IMMEDIATELY** (you won't see it again!)
7. Use this token as your password when git prompts you

### Option B: Using SSH (More secure, one-time setup)

```bash
# Generate SSH key (if you don't have one)
ssh-keygen -t ed25519 -C "your.email@example.com"

# Press Enter to accept default file location
# Press Enter for no passphrase (or set one)

# Copy SSH public key to clipboard
cat ~/.ssh/id_ed25519.pub | pbcopy

# Add to GitHub:
# 1. Go to GitHub → Settings → SSH and GPG keys
# 2. Click "New SSH key"
# 3. Paste the key and save

# Test SSH connection
ssh -T git@github.com

# Change remote URL to SSH
git remote set-url origin git@github.com:YOUR_USERNAME/database-schema-crawler.git

# Push
git push -u origin main
```

---

## Step 8: Verify Upload

1. Go to your GitHub repository: `https://github.com/YOUR_USERNAME/database-schema-crawler`
2. You should see all your files!
3. README.md should be displayed on the main page

---

## Step 9: Future Updates

After making changes to your code:

```bash
# Check what changed
git status

# Add specific files
git add src/main/java/com/dbcrawler/service/DatabaseCrawlerService.java

# Or add all changes
git add .

# Commit with descriptive message
git commit -m "Add: New endpoint for table relationships"

# Push to GitHub
git push
```

---

## Common Git Commands Reference

```bash
# View current status
git status

# View commit history
git log
git log --oneline

# View changes before staging
git diff

# View changes in staged files
git diff --staged

# Unstage files (if you added by mistake)
git reset HEAD filename.java

# Discard changes in working directory
git checkout -- filename.java

# Create a new branch
git checkout -b feature-new-endpoint

# Switch branches
git checkout main

# View all branches
git branch -a

# Delete local branch
git branch -d branch-name

# Pull latest changes from GitHub
git pull origin main

# Clone repository (on another machine)
git clone https://github.com/YOUR_USERNAME/database-schema-crawler.git
```

---

## Troubleshooting

### Issue 1: "Permission denied (publickey)"
**Solution:** You need to set up SSH keys (see Option B above) or use HTTPS with PAT.

### Issue 2: "Repository not found"
**Solution:** Check if remote URL is correct: `git remote -v`
Update if needed: `git remote set-url origin https://github.com/YOUR_USERNAME/database-schema-crawler.git`

### Issue 3: "Refusing to merge unrelated histories"
**Solution:** If repository has initial files:
```bash
git pull origin main --allow-unrelated-histories
git push -u origin main
```

### Issue 4: Branch name is 'master' instead of 'main'
**Solution:** Rename branch:
```bash
git branch -M main
git push -u origin main
```

### Issue 5: Large files won't upload
**Solution:** Check if `target/` directory is being ignored (it should be in .gitignore)
```bash
git rm -r --cached target/
git commit -m "Remove target directory"
git push
```

---

## Security Best Practices

✅ **DO:**
- Keep `.gitignore` updated
- Use environment variables for sensitive data
- Use Personal Access Tokens instead of passwords
- Add `application-local.properties` to .gitignore for local database credentials

❌ **DON'T:**
- Commit database passwords to public repositories
- Share your Personal Access Token
- Commit the `target/` directory
- Commit IDE-specific files (.idea, .vscode)

---

## Recommended Repository Settings

After pushing, configure these on GitHub:

1. **Add topics/tags:** Go to repository → About (gear icon) → Add topics
   - `spring-boot`, `java`, `database`, `jdbc`, `rest-api`, `mysql`, `mariadb`

2. **Enable GitHub Pages (optional):** For hosting documentation
   - Settings → Pages → Deploy from branch → Select `main` → `/docs`

3. **Add repository description and website URL**

4. **Create releases:** When you reach milestones
   - Releases → Create a new release → Tag version (v1.0.0)

---

## Example Complete Workflow

```bash
# 1. Navigate to project
cd /Users/aadityaajitgaikwad/Desktop/database-crawler

# 2. Initialize and add files
git init
git add .
git commit -m "Initial commit: Database Schema Crawler"

# 3. Connect to GitHub (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/database-schema-crawler.git

# 4. Push to GitHub
git push -u origin main

# 5. Enter your GitHub username and Personal Access Token when prompted
```

---

## Success Checklist

- [ ] Git repository initialized
- [ ] All files committed
- [ ] GitHub repository created
- [ ] Remote origin added
- [ ] Code pushed successfully
- [ ] README.md displays correctly on GitHub
- [ ] `.gitignore` working (target/ not uploaded)
- [ ] Repository is public/private as intended
- [ ] Description and topics added

---

## Next Steps After Upload

1. **Add badges to README:** Build status, version, license
2. **Create Issues:** Track bugs and feature requests
3. **Set up GitHub Actions:** For CI/CD (automated testing)
4. **Add Contributing guidelines:** CONTRIBUTING.md
5. **Add License:** LICENSE file (MIT, Apache 2.0, etc.)
6. **Star your own repo!** 🌟

---

## Quick Command Summary

```bash
# Complete workflow in 5 commands
cd /Users/aadityaajitgaikwad/Desktop/database-crawler
git init
git add .
git commit -m "Initial commit: Database Schema Crawler"
git remote add origin https://github.com/YOUR_USERNAME/database-schema-crawler.git
git push -u origin main
```

---

**That's it! Your project is now on GitHub! 🚀**

For help, visit: https://docs.github.com/en/get-started
