package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AgentType {

    BANK_PAYING_AGENT,
    BANK_PAYING_SUBAGENT,
    PAYING_AGENT,
    PAYING_SUBAGENT,
    ATTORNEY,
    COMMISSION_AGENT,
    ANOTHER
}
