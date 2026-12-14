# Open Questions

1. **English-only posts.** 13 posts had no Dutch version and are no longer published. They remain in git history.
   Translate some of them?
2. **Portrait.** `zero-avatar.png` is cropped from a small JCast logo and looks a bit soft. A larger original would help.
3. **Numbers shift.** Removing a post or adding one with an earlier date renumbers the newer posts (UC-001 BR-005). Acceptable?
4. **Sitemap.** It lists the home page and the posts only. That is all there is now; revisit when a page is added.
5. **Quiet repository.** GitHub switches off the daily runs after 60 days without a commit; a post waiting for its date then stays offline until the runs are switched on again.

## Decided

- Dutch only; no language switch.
- No gallery, no podcast page (the header links to jcast.dev).
- No dark mode for now.
- No About page for now; /about/ leads to the home page.
- The full name is not shown on the pages; the header shows the first name, with jcast.dev on the other side.
- Comments are loaded only when the reader asks for them (December 2026).
- Java 25, and Quarkus on its long-term support line (3.40) rather than 4.0 (December 2026).
- Every push to master publishes the blog through GitHub Actions.
