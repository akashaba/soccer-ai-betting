# Prediction Targets

The ML system must train separate models for different betting markets.

## Classification Models

Model 1:
Target = match_result
Classes:
- HOME_WIN
- DRAW
- AWAY_WIN

Model 2:
Target = over_under_2_5
Classes:
- OVER_2_5
- UNDER_2_5

Model 3:
Target = both_teams_to_score
Classes:
- YES
- NO

Model 4:
Target = first_team_to_score
Classes:
- HOME
- AWAY
- NO_GOAL

Model 5:
Target = team_win_margin
Classes:
- HOME_BY_1
- HOME_BY_2_PLUS
- DRAW
- AWAY_BY_1
- AWAY_BY_2_PLUS

Model 6:
Target = half_goal_market
Classes:
- HOME_SCORES_FIRST_HALF
- HOME_SCORES_SECOND_HALF
- AWAY_SCORES_FIRST_HALF
- AWAY_SCORES_SECOND_HALF