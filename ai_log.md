For this section, we asked Gemini 3 to translate the TUI into a Scanner app. In the prompt, we included most of the views. However, Gemini 3 did a poor job, since it kept the TUI, just made the initial login use a Scanner. After clarifying that
we wanted it to use a Scanner everywhere, Gemini did a better job,
getting the Home menu this time. However, the Home menu was still
poorly implemented; it left a lot of "TODO - left as a placeholder" in the code
where there should have been actual logic. So, we had to manually
translate the rest of the TUI views into Scanner views.
