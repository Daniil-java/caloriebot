package com.kuklin.caloriebot.telegram.utils;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum Command {
    START("/start"),
    GENERAL("/general"),
    DELETE("/deleteDish"),
    TODAY_LIST("/today")
    ;

    private final String commandText;
}
