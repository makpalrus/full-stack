ALTER TABLE game_state
    ADD COLUMN IF NOT EXISTS last_coin_game_reward_date DATE;
