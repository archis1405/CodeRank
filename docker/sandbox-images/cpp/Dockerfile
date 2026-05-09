FROM alpine:3.18
RUN apk add --no-cache g++ bash
RUN addgroup -S sandbox && adduser -S sandbox -G sandbox
USER sandbox
WORKDIR /code
