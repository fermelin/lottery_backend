package ru.hackathon.lottery.service;

import java.util.function.Supplier;

@FunctionalInterface
public interface TransactionRunner { <T> T run(Supplier<T> action); }
