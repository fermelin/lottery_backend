package ru.hackathon.lottery.service;

import java.util.List;

@FunctionalInterface
public interface WinningNumberGenerator { List<Integer> generate(); }
