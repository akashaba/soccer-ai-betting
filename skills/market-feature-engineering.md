# Market Feature Engineering

For every upcoming match, generate features from:

1. Home team's last 10 games
2. Away team's last 10 games
3. Last 10 head-to-head games between the two teams
4. Current season statistics
5. Player availability
6. Odds movement

## Team Last 10 Features

For each team calculate:

- matches_played_last_10
- wins_last_10
- draws_last_10
- losses_last_10
- goals_scored_last_10
- goals_conceded_last_10
- avg_goals_scored
- avg_goals_conceded
- clean_sheets
- failed_to_score
- over_1_5_rate
- over_2_5_rate
- over_3_5_rate
- over_4_5_rate
- btts_rate
- scored_first_rate
- conceded_first_rate
- first_half_goal_rate
- second_half_goal_rate
- win_by_2_plus_rate
- lose_by_2_plus_rate