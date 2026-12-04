# Validation

The adapter does not register a global `@ControllerAdvice`, because that would change how
unrelated `@RestController` endpoints report errors. Validation is explicit: you convert the
`BindingResult`, you store it, you redirect.

## The flow

1. The form posts to a controller method with `@Valid` and a `BindingResult`.
2. On error, convert the result with `InertiaErrors.of(result)` and store it with
   `InertiaFlash.errors(...)`.
3. Redirect back to the form.
4. The next request reads `errors` as a shared prop, and the frontend `useForm` picks it up as
   `form.errors`.

```java
@PostMapping("/users")
public Object store(@Valid @RequestBody UserForm form, BindingResult result) {
    if (result.hasErrors()) {
        InertiaFlash.errors(InertiaErrors.of(result));
        return new RedirectView("/users/create");
    }
    users.create(form.getName(), form.getEmail());
    InertiaFlash.flash("success", "User created");
    return new RedirectView("/users");
}
```

The redirect is a normal `RedirectView`. The adapter turns it into `303 See Other` after a
mutation, which is what the protocol wants.

## JSON bodies, not form encoding

The official `useForm` posts JSON. Read it with `@RequestBody`:

```java
public Object store(@Valid @RequestBody UserForm form, BindingResult result)
```

With form-encoded binding (`@ModelAttribute`), a JSON body leaves every field null, so validation
always fails with "required" errors even though the user filled the form. If you see that
symptom, check this first.

If you need multipart uploads, use `@ModelAttribute` and make the client send `FormData` with
`forceFormData: true`. The two styles cannot be mixed in one endpoint.

## The `errors` prop shape

```json
{
  "errors": {
    "email": "Email is required",
    "addresses.0.city": "City is required"
  }
}
```

- Field paths are dotted. Spring reports `addresses[0].city`; `InertiaErrors` converts it to
  `addresses.0.city`.
- When a field has several errors, the first message is kept. The protocol expects one message
  per field.
- A field with a null message becomes `Invalid value`.

## Error bags

A form can scope its errors with an error bag so two forms on one page do not overwrite each
other. The client sends the bag name in `X-Inertia-Error-Bag`, and errors arrive nested:

```json
{
  "errors": {
    "login": {
      "email": "Email is required"
    }
  }
}
```

In Vue, `useForm({ ... }, { errorBag: 'login' })`. The server needs no extra configuration: the
request filter reads the header.

## `errors` is always present

`errors` is shared on every request as an object, empty when there is nothing to report. Frontend
code can therefore read `page.props.errors.email` without a null check, and `useForm` always
finds a bag to clear.

## Bean Validation vs Spring Validator

Both work. `InertiaErrors.of(BindingResult)` reads `FieldError` entries, so it does not care
whether they came from `@NotBlank` or from a `Validator` implementation.

## Messages and i18n

`InertiaErrors` uses `FieldError.getDefaultMessage()`, which is already resolved through your
`MessageSource`. Put the messages in `messages.properties` as usual.
