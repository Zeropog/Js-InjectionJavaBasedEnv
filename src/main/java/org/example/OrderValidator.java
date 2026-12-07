package org.example;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class OrderValidator {

    private final String jsCode;   // read once, reused for every order

    public OrderValidator() {
        this.jsCode = loadRule("/rules/validation.js");
    } //Defining the constructor here...

    public ValidationResult validate(String orderJson) {
        try (Context context = Context.newBuilder("js")
                .allowAllAccess(false) /// check on this in depth
                .build()) {

            context.eval("js", jsCode);
            Value function = context.getBindings("js").getMember("validateOrder");

            // call JSON.parse directly, no global "inputJson" variable needed
            Value order = context.eval("js", "JSON.parse").execute(orderJson);
            Value result = function.execute(order);

            // copy into plain Java objects BEFORE the context closes
            boolean valid = result.getMember("valid").asBoolean();
            List<String> errors = new ArrayList<>();
            Value jsErrors = result.getMember("errors");
            for (int i = 0; i < jsErrors.getArraySize(); i++) {
                errors.add(jsErrors.getArrayElement(i).asString());
            }
            return new ValidationResult(valid, errors);
        }
    }

    private static String loadRule(String path) {
        try (InputStream in = OrderValidator.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException(path + " not found on classpath");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}