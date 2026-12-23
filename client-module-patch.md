# Edits to your existing clientmanager files

## ClientService.java

1. Add the import and a field + constructor parameter:

```java
import com.example.authentication_system.developer.DeveloperService;
...
private final DeveloperService developers;
// add DeveloperService developers to the constructor parameter list and: this.developers = developers;
```

2. Add this helper method anywhere in the class:

```java
/** Only approved developers (or platform admins) may create or change applications. */
private void requireDeveloper(Actor actor) {
    if (!actor.admin()) developers.requireApproved(actor.id());
}
```

3. Call it as the FIRST line of these three methods:

```java
register(...)      -> requireDeveloper(actor);
update(...)        -> requireDeveloper(actor);
rotateSecret(...)  -> requireDeveloper(actor);
```

Leave get(), list() and disable() alone: owners can always view their apps, and switching an app OFF is always safe.

## ClientController.java

Add this handler inside the nested `Errors` class (imports: DeveloperRequiredException; HttpStatus and Map are already imported):

```java
@ExceptionHandler(DeveloperRequiredException.class)
ResponseEntity<Map<String, String>> developerRequired(DeveloperRequiredException e) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
}
```

import com.example.authentication_system.developer.DeveloperRequiredException;

## application.yaml

```yaml
argus:
  developer:
    auto-approve: true   # false = new developers wait as PENDING until an admin approves them
```
