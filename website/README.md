# Malik Mobile IC — Website (`website/`)

Static, responsive, bilingual (**English / اردو**) website built from your real **Malik Mobile IC v3.1** project data — no build step required.

## Included
- **82 real scrap rates** from `MandiRateCatalog.kt` with search & category filters
- **1,421 verified IC part numbers** searchable offline (**PKR rates intentionally hidden** to match your live customer setting)
- **Easy Lot Calculator** with saved browser state & 1-tap WhatsApp estimate
- **Day / Night mode**, **English / Urdu (RTL)** toggle, **App v3.1 install guide**, **Contact Dealers** (`Malik Rizwan`, `Ali Malik`, `Ali Shan`), and **Privacy Policy**
- Real images copied from `app/src/main/res/drawable/`

## Publish Live (Free)
### Option 1: GitHub Pages (Auto-update on every push)
1. Push this repo (including `website/` and `.github/workflows/deploy-website.yml`) to GitHub.
2. Go to **Settings → Pages**.
3. Under **Build and deployment → Source**, select **GitHub Actions**.
4. Now go to **Actions → Deploy Website to GitHub Pages → Run workflow** (after that, every push to `website/` auto-updates the live site!).
5. Optional: in `website/index.html`, replace `#githubReleaseLink` `href` with your direct `MalikMobileIC-v3.1-release.apk` release URL.

### Option 2: Netlify Drop (Fastest — 30 seconds)
1. Open [app.netlify.com/drop](https://app.netlify.com/drop).
2. Drag and drop the `website/` folder.
3. Get your instant live HTTPS link to share with customers on WhatsApp!

### Option 3: Firebase Hosting
1. Run `firebase init hosting` and set public directory to `website`.
2. Run `firebase deploy --only hosting`.
