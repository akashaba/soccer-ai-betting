# Player Prop Markets

Player markets require additional data.

Required data:

- starting lineup
- player minutes played
- goals
- assists
- shots
- shots on target
- penalties taken
- expected goals
- expected assists
- injury status
- suspension status
- team attacking strength
- opponent defensive weakness

## Player Features

For each player calculate:

- goals_last_5
- goals_last_10
- shots_last_5
- shots_on_target_last_5
- avg_minutes_last_5
- xg_last_5
- xg_last_10
- starts_last_5
- penalty_taker_status
- anytime_goal_rate
- first_goal_rate

## Warning

Do not predict player scorer markets unless lineup data is available. 
If confirmed lineup is missing, mark prediction confidence as LOW.