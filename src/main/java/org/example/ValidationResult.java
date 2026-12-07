package org.example;

import java.util.List;

public record ValidationResult(boolean valid, List<String> errors) {

}