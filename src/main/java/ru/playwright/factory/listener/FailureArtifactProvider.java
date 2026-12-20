package ru.playwright.factory.listener;

public interface FailureArtifactProvider {

    default FailureArtifacts collectFailureArtifacts() {
        return FailureArtifacts.empty();
    }
}
