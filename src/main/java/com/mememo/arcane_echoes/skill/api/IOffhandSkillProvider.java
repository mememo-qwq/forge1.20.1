package com.mememo.arcane_echoes.skill.api;

import org.jetbrains.annotations.Nullable;

public interface IOffhandSkillProvider {

    @Nullable
    Skill modifySkill(int slot, @Nullable Skill originalSkill);
}
