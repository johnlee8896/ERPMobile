# Android development rules

- Always put each Java or Kotlin `if` body inside `{}`. This includes one-line `return`, `throw`, `break`, and `continue` branches.
- Use `{}` for the final `else` body too. `else if` chains are fine; each `if` body still requires braces.
- Review every modified file for missing braces before committing. Keep formatting-only fixes free of behavior changes.
