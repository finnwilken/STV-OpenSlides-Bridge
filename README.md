# STV OpenSlides Bridge

This tools allows to use [OpenSlides](https://openslides.com/) with
the [Single Transferable Vote](https://github.com/BGehrels/singleTransferableVoteElections-web) (STV) System. It
automatically downloads all ballots and inserts into STV for further counting.

## Setup in OpenSlides:
The ballot uses cumulative voting, so enable vote accumulation in the meeting settings.

For an election with `n` candidates, create a ballot with these settings:

- Voting type: ```non-nominal```
- Election method:``Yes per candidate``
- Minimum amount of votes: ```1```
- Maximum amount of votes : $\frac{n \cdot (n+1)}{2}$
- Maximum amount of votes per option: $n$
- General rejection: must be enabled
- General abstain: must be enabled 

General rejection maps to the ``Nein`` on the paper version  
General abstain maps to writing no numbers on the paper version

## Using the Tool
The poll must be finished, and you need permission to manage it.

1. Start the script.
2. Enter the meeting ID and press Enter.
3. Enter the poll ID and press Enter.
4. Wait until it reports "done".
5. In the STV web interface, set each candidate's gender and the number of seats using the edit button.
6. Evaluate the election as you would with paper ballots.