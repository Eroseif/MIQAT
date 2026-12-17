# How to publish an official announcement in MIQAT

MIQAT's **News** screen reads `announcements.json` from this repository (the file in the repo root).
Edit that file on GitHub (it works in a phone browser: open the file, tap the pencil, edit, commit).
The app picks up a change within a few minutes; around 29 Sha'ban, 29 Ramadan and 29 Dhu al-Qa'dah it checks every minute while it is open.

## Rules (the app enforces some of them)
- Only add something the country's **official authority** has announced. Never add a prediction.
- Every item needs `sourceName` and an `https://` `sourceUrl` that links to the official statement. Items without them are ignored by the app.
- `date` is the Gregorian date the day falls on (for example the first day of Ramadan), as `YYYY-MM-DD`.
- `announcedAt` is when it was announced, in UTC, as `YYYY-MM-DDTHH:MM:SSZ`.
- Each `id` must be unique, for example `dz-ramadan-1448`.
- `event` is one of: `RAMADAN_START`, `EID_AL_FITR`, `EID_AL_ADHA`, `ISLAMIC_NEW_YEAR`, `OTHER`. For `OTHER`, also set `title`.
- Keep the commas right. If the file has a mistake the app keeps showing the last good copy.

## Template (put inside the `items` list, separate items with a comma)
```json
{
  "id": "xx-ramadan-1448",
  "country": "XX",
  "countryName": "Country name",
  "authority": "Name of the official body",
  "event": "RAMADAN_START",
  "date": "2027-02-08",
  "announcedAt": "2027-02-06T18:30:00Z",
  "note": "",
  "sourceName": "Name of the official source",
  "sourceUrl": "https://official-site.example/statement"
}
```
Also update `"updated"` at the top to the time of your edit.

## Stop each edit from rebuilding the APK
In `.github/workflows/build.yml`, change the push trigger so edits to these files do not start a build, for example:
`"push": { "branches": ["main", "master"], "paths-ignore": ["announcements.json", "ANNOUNCEMENTS_GUIDE.md"] }`
