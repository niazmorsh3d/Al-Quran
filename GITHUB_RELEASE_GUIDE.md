# GitHub থেকে Signed Release APK নেওয়ার সহজ নিয়ম

এই প্রজেক্টে অটোমেটিক **Signed Release APK** বিল্ড করার জন্য `.github/workflows/android-release.yml` ফাইলটি যোগ করা হয়েছে।

## ধাপ ১: নিজের Keystore বানান (একবারই করতে হবে)

আপনার কম্পিউটার বা ফোনের Termux-এ নিচের কমান্ডটি চালান (খেয়াল রাখুন: alias অবশ্যই `upload` হতে হবে):

```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

এরপর `my-upload-key.jks` ফাইলটি নিরাপদে ব্যাকআপ রাখুন। **কখনো এটি সরাসরি GitHub-এ আপলোড করবেন না।**

## ধাপ ২: Keystore-কে Base64 করুন

Linux / macOS / Termux:

```bash
base64 -w 0 my-upload-key.jks
```

(macOS-এ `-w 0` না চললে: `base64 -i my-upload-key.jks | tr -d '\n'`)

এতে একটি লম্বা লেখা পাবেন—সেটি কপি করে রাখুন।

## ধাপ ৩: GitHub Secrets-এ ৩টি তথ্য দিন

আপনার GitHub রিপোজিটরিতে যান:
**Settings → Secrets and variables → Actions → New repository secret**

নিচের হুবহু এই ৩টি নামে সেভ করুন:

1. `KEYSTORE_BASE64` → ধাপ ২-এর লম্বা Base64 লেখাটি
2. `STORE_PASSWORD` → Keystore বানানোর সময় যে স্টোর পাসওয়ার্ড দিয়েছেন
3. `KEY_PASSWORD` → Keystore বানানোর সময় যে কী পাসওয়ার্ড দিয়েছেন

## ধাপ ৪: Signed Release APK ডাউনলোড করুন

- **Actions ট্যাব থেকে:** প্রজেক্ট GitHub-এ পুশ হলে (অথবা **Actions → Build Signed Release APK → Run workflow** চাপলে) বিল্ড শেষ হওয়ার পর **Artifacts** সেকশন থেকে `Al-Quran-<version>-signed-release` ডাউনলোড করুন।
- **Releases পেজ থেকে (ঐচ্ছিক):** `v2026.12.22` এর মতো কোনো Git tag পুশ করলে APK সরাসরি GitHub **Releases** পেজেও চলে আসবে।
