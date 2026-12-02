# AutoEx — Documentation

## At a glance

Select the contract you need; application policy stays with this consumer.

[Module overview](../README.md)

| Guide | Contract |
|---|---|
| [Execution and ownership](execution/README.md) | Source ownership, configuration, launch identity and test selection. |
| [Journeys and synchronization](journeys/README.md) | Page transitions, account lifecycle, causal observations and business gates. |
| [API contracts](api/README.md) | Requests, independent expected values, correlation and API acceptance. |
| [Evidence and publication](reporting/README.md) | Extent ownership, expandable evidence, screenshots and output paths. |

```mermaid
flowchart LR
  Overview["Overview"] -->|selects| Run["Execution"]
  Overview -->|follows| Journey["Journeys"]
  Overview -->|checks| Api["API"]
  Overview -->|audits| Evidence["Extent"]
```

<details>
<summary>Legend — contract ownership</summary>

- The arrows select documentation; they do not impose an execution order. Each guide retains the relevant source, configuration, acceptance and evidence limits.

</details>
