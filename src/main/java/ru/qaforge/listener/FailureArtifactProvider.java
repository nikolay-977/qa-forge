package ru.qaforge.listener;

public interface FailureArtifactProvider {

    default FailureArtifacts collectFailureArtifacts() {
        return FailureArtifacts.empty();
    }
}
